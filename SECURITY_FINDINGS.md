# Security Findings Report

Scope: source-code review and remediation of the local Spring Boot/Thymeleaf/HTMX PC Part Picker application, focused on input fields, search/filter fields, form handlers, and their rendered output.

Remediation status: fixed in the current worktree on 2026-06-19. Verification: `mvn test` passes with 31 tests.

## Summary

| ID | Severity | Status | Finding |
| --- | --- | --- | --- |
| SEC-01 | High | Fixed | Reflected XSS through arbitrary search/filter query parameters rendered into inline JavaScript |
| SEC-02 | High | Fixed | CSRF protection is disabled for build mutation and admin import endpoints |
| SEC-03 | Medium | Fixed | Search/filter inputs can trigger expensive full-category scans and page-offset crashes |
| SEC-04 | Medium | Fixed | Imported external URLs are trusted in `href`/`src` sinks without scheme/domain validation |
| SEC-05 | Medium | Fixed | Default admin credentials are `admin` / `admin` when environment variables are not set |
| SEC-06 | Low | Fixed | Registration and saved-build inputs rely on client/database validation instead of server-side validation |

## Remediation Summary

- SEC-01: Removed user-controlled JavaScript-string interpolation from filter-chip buttons and stopped preserving arbitrary query parameters in the rendered filter model.
- SEC-02: Re-enabled Spring Security CSRF protection for `/builds/**` and `/admin/imports`, then added CSRF hidden fields to the affected POST forms.
- SEC-03: Added query length limits, page clamping, sort allowlisting, price normalization, filter key/value allowlisting, and safe offset handling in catalog pagination.
- SEC-04: Added a centralized `http`/`https` URL allowlist for imported/stored URL fields and render/API sinks.
- SEC-05: Removed the `admin` / `admin` fallback credentials; blank admin credentials now disable the bootstrap admin user, and setting only one admin credential fails startup.
- SEC-06: Added server-side email, password, display-name, and build-name validation.

## SEC-01: Reflected XSS Through Filter Chip `onclick`

Severity: High

Affected endpoint:

- `GET /parts?category=...`

Original evidence:

- `CatalogController.parts()` accepts every request parameter as `allParams` and only removes `lang`: `src/main/java/bg/kaloyan/pcpartpicker/web/CatalogController.java:42-49`.
- The same attacker-controlled map is exposed to the template: `src/main/java/bg/kaloyan/pcpartpicker/web/CatalogController.java:64`.
- `product-list.html` iterates all parameters and renders unknown parameter names/values as selected filter chips: `src/main/resources/templates/fragments/product-list.html:4-32`.
- The remove button builds inline JavaScript with raw parameter key/value interpolation:
  `th:attr="onclick=|clearFilterCheckbox('${entry.key}', '${val}')|"` at `src/main/resources/templates/fragments/product-list.html:31-32`.

Original exploitability:

Most visible text is rendered with `th:text`, which is normally escaped. This specific sink is different: attacker-controlled query parameter names and values are inserted into a JavaScript string inside an event-handler attribute. HTML escaping is not the same as JavaScript-string escaping; a quote-breaking value can terminate the string and run attacker-controlled JavaScript when the victim clicks the chip's clear button.

Example proof-of-concept URL:

```text
/parts?category=CPU&evil=%27);alert(document.domain);//
```

Original expected vulnerable behavior:

- The page renders a filter chip for the unknown `evil` parameter.
- Clicking that chip's `x` button executes injected JavaScript in the application origin.

Original impact:

- Account/session actions in the victim's browser.
- Admin impact if an admin opens a crafted catalog URL.
- Can be chained with SEC-02 because admin import CSRF is explicitly disabled.

## SEC-02: CSRF Disabled On Mutating Endpoints

Severity: High

Affected endpoints:

- `POST /builds/items`
- `POST /builds/items/remove`
- `POST /admin/imports`

Original evidence:

- Spring Security disables CSRF for `/builds/**` and `/admin/imports`: `src/main/java/bg/kaloyan/pcpartpicker/config/SecurityConfig.java:25`.
- Build mutation handlers update the server-side session build: `src/main/java/bg/kaloyan/pcpartpicker/web/BuildController.java:23-52`.
- Admin imports are a state-changing admin action: `src/main/java/bg/kaloyan/pcpartpicker/web/AdminImportController.java:28-37`.
- The public add/remove build forms do not include CSRF tokens because the endpoints are ignored: `src/main/resources/templates/fragments/product-list.html:209-214`, `src/main/resources/templates/product-detail.html:59-62`, `src/main/resources/templates/fragments/build-panel.html:21-24`, and `src/main/resources/templates/list.html:222-225`.
- The admin import form also has no CSRF token: `src/main/resources/templates/admin/imports.html:38-57`.

Original exploit path:

- An attacker hosts a page that auto-submits a form to `POST /builds/items` with a chosen `productId`. Any visiting user gets their current build modified.
- If an authenticated admin visits an attacker page, the page can submit to `POST /admin/imports` with chosen `source`, `category`, and `limit`. The controller clamps `limit` to 500, but each request can still trigger import work.

Original impact:

- Forced build modification for normal users.
- Forced admin imports and resource consumption for admins.
- Stronger impact when chained with SEC-01, because XSS can issue same-origin requests directly.

## SEC-03: Search/Filter Inputs Can Cause Full Scans And Crashes

Severity: Medium

Affected endpoint:

- `GET /parts`

Original evidence:

- The controller accepts `q`, `sort`, `page`, `compatible`, `minPrice`, `maxPrice`, and arbitrary query parameters without length, count, or page upper bounds: `src/main/java/bg/kaloyan/pcpartpicker/web/CatalogController.java:35-42`.
- Category searches with filters load every candidate product for the category before applying price/spec/compatibility filters in memory: `src/main/java/bg/kaloyan/pcpartpicker/service/ProductCatalogService.java:71-82` and `src/main/java/bg/kaloyan/pcpartpicker/service/ProductCatalogService.java:84-135`.
- Pagination is applied after filtering: `src/main/java/bg/kaloyan/pcpartpicker/service/ProductCatalogService.java:162-174`.
- The offset is cast from `long` to `int`: `src/main/java/bg/kaloyan/pcpartpicker/service/ProductCatalogService.java:162`. Very large `page` values can overflow the cast and make `subList(start, end)` receive a negative start index.

Original exploit path:

- Use a very large `page` value such as `/parts?category=CPU&page=2147483647` to attempt a server error through offset overflow.
- Send many arbitrary filter keys/values or long query strings to force repeated full-category scans and string comparisons.
- Add `compatible=true` when the session has selected products to force compatibility checks per candidate.

Original impact:

- Request-level denial of service as the catalog grows.
- 500 responses from hostile pagination input.
- Avoidable CPU and memory pressure on unauthenticated/public endpoints.

## SEC-04: Imported URLs Are Trusted In Browser Sinks

Severity: Medium

Affected views:

- Product list image rendering.
- Product detail image and offer link rendering.
- Build/list selected-product image rendering.

Original evidence:

- `ImportService` stores candidate `sourceUrl`, `imageUrl`, and offer URL values directly: `src/main/java/bg/kaloyan/pcpartpicker/importing/ImportService.java:100-117` and `src/main/java/bg/kaloyan/pcpartpicker/importing/ImportService.java:126-129`.
- `Product.imageOrPlaceholder()` returns any non-blank `imageUrl`: `src/main/java/bg/kaloyan/pcpartpicker/domain/Product.java:168-170`.
- Templates render those values into browser URL sinks: `src/main/resources/templates/fragments/product-list.html:153`, `src/main/resources/templates/product-detail.html:42`, `src/main/resources/templates/product-detail.html:90`, and `src/main/resources/templates/list.html:202-203`.

Original exploit path:

- If a source adapter, fixture, seed, or compromised upstream source imports an unsafe URL scheme, users later receive that URL in a clickable link or image source.
- The highest-risk sink is `offer.offerUrl` in `th:href`, because unsafe schemes such as `javascript:` can execute when clicked if not rejected by the framework/browser combination.

Original impact:

- Stored client-side injection or malicious navigation.
- User tracking through externally controlled image URLs.
- Future adapters can accidentally introduce this bug because the storage and rendering layer does not enforce a URL policy.

## SEC-05: Default Admin Credentials

Severity: Medium

Affected configuration:

- Admin user setup.

Original evidence:

- Default admin username and password both fall back to `admin`: `src/main/resources/application.yml:28-31`.
- The admin account is created by `UserDetailsService` when the username matches the configured admin username: `src/main/java/bg/kaloyan/pcpartpicker/config/SecurityConfig.java:36-44`.
- HTTP Basic is enabled in addition to form login: `src/main/java/bg/kaloyan/pcpartpicker/config/SecurityConfig.java:31`.

Original exploit path:

- If the application is deployed without `APP_ADMIN_USERNAME` and `APP_ADMIN_PASSWORD`, an attacker can authenticate with `admin` / `admin` and access `/admin/**`.

Original impact:

- Full access to admin import functionality.
- Easier exploitation of SEC-02 and the import pipeline.

## SEC-06: Weak Server-Side Validation For Registration And Saved Build Names

Severity: Low

Affected endpoints:

- `POST /register`
- `POST /profile/builds/save`

Original evidence:

- Registration accepts raw `email`, `password`, and `displayName`: `src/main/java/bg/kaloyan/pcpartpicker/web/AuthController.java:24-38`.
- `UserService.register()` lowercases/trims email but does not enforce email format, password length/strength, or display-name length before persistence: `src/main/java/bg/kaloyan/pcpartpicker/service/UserService.java:20-30`.
- The fallback display name uses `email.substring(0, email.indexOf('@'))`, which fails if the submitted email has no `@`: `src/main/java/bg/kaloyan/pcpartpicker/service/UserService.java:28`.
- Client-side password length exists in HTML, but it is not a server-side security boundary: `src/main/resources/templates/register.html:65`.
- Saved build names are trimmed and persisted without explicit length validation: `src/main/java/bg/kaloyan/pcpartpicker/service/BuildService.java:96-104`, while the database column is 160 chars: `src/main/java/bg/kaloyan/pcpartpicker/domain/PcBuild.java:40-41`.

Original exploit path:

- Submit registration directly without browser validation, for example with malformed email or short password.
- Submit overlong display names/build names to trigger persistence errors.

Original impact:

- Weak-password accounts if users register through non-browser clients.
- Avoidable 500 errors and noisy exception paths from malformed or oversized inputs.

## Notes On Issues Not Found

- I did not find classic SQL injection in the `q` search field. Product search uses JPA Criteria predicates rather than string-built SQL: `src/main/java/bg/kaloyan/pcpartpicker/service/ProductCatalogService.java:32-47` and `src/main/java/bg/kaloyan/pcpartpicker/service/ProductCatalogService.java:71-82`.
- Most user/imported text display uses `th:text`, which reduces normal HTML injection risk. The main exception found is the JavaScript event-handler context in SEC-01.
- Profile build deletion/loading checks ownership by user ID before mutation: `src/main/java/bg/kaloyan/pcpartpicker/service/BuildService.java:107-134`.
