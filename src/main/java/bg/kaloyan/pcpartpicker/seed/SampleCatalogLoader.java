package bg.kaloyan.pcpartpicker.seed;

import bg.kaloyan.pcpartpicker.domain.AppUser;
import bg.kaloyan.pcpartpicker.domain.Merchant;
import bg.kaloyan.pcpartpicker.domain.Offer;
import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.PriceSnapshot;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import bg.kaloyan.pcpartpicker.repository.AppUserRepository;
import bg.kaloyan.pcpartpicker.repository.MerchantRepository;
import bg.kaloyan.pcpartpicker.repository.PriceSnapshotRepository;
import bg.kaloyan.pcpartpicker.repository.ProductRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class SampleCatalogLoader implements ApplicationRunner {

    private static final Map<String, String> SEED_IMAGES = new java.util.HashMap<>();
    static {
        SEED_IMAGES.put("seed-case-cc560-v2", "https://img-cdn.heureka.group/v1/80a2f940-a016-401b-89b1-4a6e23ec28ce.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-4000d", "https://img-cdn.heureka.group/v1/02b5e598-73f0-43db-ac48-79f77f8e2709.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-500dx", "https://img-cdn.heureka.group/v1/b7d39681-f496-47f5-b274-309923c63f90.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-h5-flow", "https://img-cdn.heureka.group/v1/2fd636b5-110d-5f7d-a6e3-1075ba9d669d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-lancool-216", "https://img-cdn.heureka.group/v1/9649bebb-aef5-43c5-a784-f59dc3463571.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-north", "https://img-cdn.heureka.group/v1/c9352a63-d578-44ac-882e-4eaec7227fc1.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-pop-air", "https://img-cdn.heureka.group/v1/04d5f1b3-74c6-4669-b860-7a55c2669047.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-td500-v2", "https://img-cdn.heureka.group/v1/dbc39020-2ab6-4ea8-83aa-238abf593b09.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-xt-pro-ultra", "https://img-cdn.heureka.group/v1/ccf5c06e-bd24-4004-8a47-3b4711fbb7d4.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-zalman-s2", "https://img-cdn.heureka.group/v1/80a2f940-a016-401b-89b1-4a6e23ec28ce.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-ak400", "https://img-cdn.heureka.group/v1/8acd78b7-c246-4d48-8748-671ee7942398.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-ak620", "https://img-cdn.heureka.group/v1/8acd78b7-c246-4d48-8748-671ee7942398.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-dark-rock-pro-5", "https://img-cdn.heureka.group/v1/84d9ea84-a0ec-478c-8770-ff965645e517.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-freezer-36", "https://img-cdn.heureka.group/v1/6fe30cd4-7eeb-4a4f-af10-7cf0a31698ad.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-h100i", "https://img-cdn.heureka.group/v1/9e7be339-88a2-4068-ad05-62a345227d03.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-hyper-212", "https://img-cdn.heureka.group/v1/7f349ec7-5c51-4f96-9be3-dd6a7c560b3b.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-kraken-360", "https://img-cdn.heureka.group/v1/18ee6c66-a84e-4854-aa07-350b37057009.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-lf3-240", "https://img-cdn.heureka.group/v1/3d47ebb0-18dc-469f-84d1-d67670bf913b.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-lf3-360", "https://img-cdn.heureka.group/v1/b6e208eb-01e1-5a82-a9fa-ab25be54db7f.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-nh-d15", "https://img-cdn.heureka.group/v1/9ce25b65-56e2-4eb2-ac19-059e97914e48.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-14400f", "https://img-cdn.heureka.group/v1/fa8bf2c9-cf9f-4a9a-8241-66249178197a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-14600k", "https://img-cdn.heureka.group/v1/caa20ecc-b786-4ad3-8f32-68e90fe9b0bd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-265k", "https://img-cdn.heureka.group/v1/b8ae8faf-93d6-4335-a5d7-90d5825925ad.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5600", "https://img-cdn.heureka.group/v1/47f44e35-c3f5-46dd-8bd3-d885131bc9ca.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7600", "https://img-cdn.heureka.group/v1/58484084-b72b-4434-9071-549e5638376a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7700", "https://img-cdn.heureka.group/v1/82c10477-f401-4959-9eb7-5539d7f3008e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7800x3d", "https://img-cdn.heureka.group/v1/25ac1a80-31c3-48b4-b62b-a5a00d999d04.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-9600x", "https://img-cdn.heureka.group/v1/94484d7b-e23c-52ec-be5e-35abe599d115.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-9700x", "https://img-cdn.heureka.group/v1/1ce28722-af25-49a2-a2ab-f5a1eac7a612.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-9900x", "https://img-cdn.heureka.group/v1/e60f1c6f-bc77-507f-b127-afd6a7054051.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-7800xt", "https://img-cdn.heureka.group/v1/4a035e60-008e-4017-8f85-c5d0dbf3300a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4060", "https://img-cdn.heureka.group/v1/b1af93cb-753f-4c02-98e8-9d7720a7ca03.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4060ti", "https://img-cdn.heureka.group/v1/c0e00df5-cd90-46df-932d-28bb7056150f.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4070super", "https://img-cdn.heureka.group/v1/9d8905c0-3a86-4222-94f4-b050be7b04d7.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4070ti-super", "https://img-cdn.heureka.group/v1/43393ecc-ed77-47a0-bf1a-f413c03f4eb3.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx5070", "https://img-cdn.heureka.group/v1/5449ee7c-2afe-4695-a69d-51537e430866.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx5080", "https://img-cdn.heureka.group/v1/9e8fdedd-dc0f-49cb-853a-dcd9ceea6f0a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx7600xt", "https://img-cdn.heureka.group/v1/994ff51f-6aed-4969-805e-74796bdc564e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx7700xt", "https://img-cdn.heureka.group/v1/4a035e60-008e-4017-8f85-c5d0dbf3300a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx9070xt", "https://img-cdn.heureka.group/v1/dd616830-3369-4a1f-aa14-38fdf0a4cf2c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx2080ti", "https://img-cdn.heureka.group/v1/e6beb8d6-830d-5d11-83ec-0d0d9e9c46ec.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx2080super", "https://img-cdn.heureka.group/v1/e6beb8d6-830d-5d11-83ec-0d0d9e9c46ec.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx2080", "https://img-cdn.heureka.group/v1/e6beb8d6-830d-5d11-83ec-0d0d9e9c46ec.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx2070super", "https://img-cdn.heureka.group/v1/09ba7425-4a00-4a0c-8400-4e81634cba90.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx2070", "https://img-cdn.heureka.group/v1/594af605-26f5-5577-aee5-cd487246d84c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx2060super", "https://img-cdn.heureka.group/v1/985e7b39-3d89-4ebf-9b8d-0884da278450.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx2060", "https://img-cdn.heureka.group/v1/985e7b39-3d89-4ebf-9b8d-0884da278450.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3090ti", "https://img-cdn.heureka.group/v1/2fb9e082-1f6d-410e-8258-a60ef0f4ae7c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3090", "https://img-cdn.heureka.group/v1/2fb9e082-1f6d-410e-8258-a60ef0f4ae7c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3080ti", "https://img-cdn.heureka.group/v1/f97500d1-d0d5-5cb1-8078-f69215f916d3.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3080", "https://img-cdn.heureka.group/v1/6a952596-b1b4-5c8e-ba26-037e94ec4d40.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3070ti", "https://img-cdn.heureka.group/v1/a38ddb1e-a83c-5ca4-bfbf-0b01a9360a5c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3070", "https://img-cdn.heureka.group/v1/0babb8b9-8153-4727-8d6e-03b816003d1e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3060ti", "https://img-cdn.heureka.group/v1/50e60f6c-abd1-4528-bffb-3dabc0943cfd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3060", "https://img-cdn.heureka.group/v1/76d76253-2ce4-5001-9975-5a66c301cb08.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx3050", "https://img-cdn.heureka.group/v1/f8daff05-16ad-5bfa-88f4-0089ac72454c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4090", "https://img-cdn.heureka.group/v1/40f2ccd8-0186-4e70-b633-e6a7600a13ac.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4080super", "https://img-cdn.heureka.group/v1/e6beb8d6-830d-5d11-83ec-0d0d9e9c46ec.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4080", "https://img-cdn.heureka.group/v1/e6beb8d6-830d-5d11-83ec-0d0d9e9c46ec.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4070ti", "https://img-cdn.heureka.group/v1/a38ddb1e-a83c-5ca4-bfbf-0b01a9360a5c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx4070", "https://img-cdn.heureka.group/v1/951b5e9e-568e-5e95-b361-6c5f42fd92df.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx5090", "https://img-cdn.heureka.group/v1/1de094ef-c637-5ea4-aa88-de6b0e12ed6f.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx5070ti", "https://img-cdn.heureka.group/v1/02dbbdad-bcf6-5703-be24-c4f6bf3031ef.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rtx5060", "https://img-cdn.heureka.group/v1/35574b6b-9de7-42bf-b61b-e35480a588bb.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx5700xt", "https://img-cdn.heureka.group/v1/74ce07ec-a725-44c1-b07b-f849066e9b99.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx5700", "https://img-cdn.heureka.group/v1/7ab0a1b9-322e-47c5-943a-456878ef69a2.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx5600xt", "https://img-cdn.heureka.group/v1/a7365661-c12d-5c0d-9b38-0907e9127233.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx5500xt", "https://img-cdn.heureka.group/v1/cbfb869c-bfa9-5b40-9c41-ac1332499dfe.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6950xt", "https://img-cdn.heureka.group/v1/cbfb869c-bfa9-5b40-9c41-ac1332499dfe.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6900xt", "https://img-cdn.heureka.group/v1/11d3c9ba-bac4-4a1a-bd8b-bf46202e9c4a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6800xt", "https://img-cdn.heureka.group/v1/b718a75e-72b4-5f37-be28-8d236e5ef616.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6800", "https://img-cdn.heureka.group/v1/b718a75e-72b4-5f37-be28-8d236e5ef616.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6750xt", "https://img-cdn.heureka.group/v1/d66a5cc1-8287-53f0-a33b-4a7369fcd739.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6700xt", "https://img-cdn.heureka.group/v1/4bd5f6ab-2a1c-4996-8f74-0a9c6f7089e1.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6650xt", "https://img-cdn.heureka.group/v1/0a5e71d4-55ae-5e9e-b9be-894241bed62a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6600xt", "https://img-cdn.heureka.group/v1/0a5e71d4-55ae-5e9e-b9be-894241bed62a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6600", "https://img-cdn.heureka.group/v1/b69e9e38-7fe7-5a0f-9fce-e8b8bd16c084.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx6500xt", "https://img-cdn.heureka.group/v1/97ee5e2d-ff01-4938-b438-3d696dda52dc.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx7900xtx", "https://img-cdn.heureka.group/v1/4afedffb-ff7a-5e6d-b777-49f21a48bbe5.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx7900xt", "https://img-cdn.heureka.group/v1/4afedffb-ff7a-5e6d-b777-49f21a48bbe5.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx7900gre", "https://img-cdn.heureka.group/v1/a55e8050-7aca-4098-9de0-7547a9773a63.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx7600", "https://img-cdn.heureka.group/v1/cb1fa69f-d74e-44b6-92c5-43e259627860.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx9070", "https://img-cdn.heureka.group/v1/cbfb869c-bfa9-5b40-9c41-ac1332499dfe.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-gpu-rx9060xt", "https://img-cdn.heureka.group/v1/03124335-4881-4ad5-8927-3ac8d861e87d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-hdd-barracuda-4tb", "https://img-cdn.heureka.group/v1/62bc480e-ad57-4cbf-99c7-a07f3d2d237c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b650-aorus", "https://img-cdn.heureka.group/v1/bd8d145f-fff7-4746-99b1-e9570d7c2b99.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b650-tomahawk", "https://img-cdn.heureka.group/v1/0bf71b9e-5023-4947-bd1a-7a94ff417fbd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b650-tuf", "https://img-cdn.heureka.group/v1/cf2d14dc-2c3b-445e-aaeb-922550e61f46.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b650m-gaming-plus", "https://img-cdn.heureka.group/v1/a9709a83-945d-5c39-925b-bdcf50219d78.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b650m-pro-rs", "https://img-cdn.heureka.group/v1/e5927fbf-9fc0-4c54-be73-e1be9628aae7.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b760-p-wifi-ddr4", "https://img-cdn.heureka.group/v1/b22fd6b7-7396-4a59-b983-08bb16966b1e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b760m-d4", "https://img-cdn.heureka.group/v1/6ea29d79-bf48-4d04-b07a-96420448d559.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-x870-tomahawk", "https://img-cdn.heureka.group/v1/0bf71b9e-5023-4947-bd1a-7a94ff417fbd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-z790-aorus", "https://img-cdn.heureka.group/v1/c050ef3d-41b2-4939-a462-74663b325528.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-z790-f-ii", "https://img-cdn.heureka.group/v1/03a0c7e4-be37-47b4-9c27-94ad8c17a958.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-24g4x", "https://img-cdn.heureka.group/v1/e3139fbc-1f58-4dc1-9dc5-da864fbdea87.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-24gn60r", "https://img-cdn.heureka.group/v1/5d980b37-eba1-4a78-b078-4aef79b9ac80.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-27gp850", "https://img-cdn.heureka.group/v1/c9e92666-d09d-43ab-9596-db1ad1019992.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-27gr93u", "https://img-cdn.heureka.group/v1/9ee7ffc5-045e-4667-9dfe-3c1e5582e2e9.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-aw3423dwf", "https://img-cdn.heureka.group/v1/d6fb73f9-dca1-5555-a4b9-0f48263f196f.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-g2724d", "https://img-cdn.heureka.group/v1/1cfdf376-e860-5f4d-8402-711648a76524.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-g5-32", "https://img-cdn.heureka.group/v1/99bae7a7-42d6-4a24-bf39-b36f5cf542fe.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-m27q", "https://img-cdn.heureka.group/v1/a04073c3-c526-4314-b3d7-49a5295429fb.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-oled-g8", "https://img-cdn.heureka.group/v1/1fba1a2a-4bfd-566c-aa96-49113d3b6459.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-monitor-q27g4x", "https://img-cdn.heureka.group/v1/72ab1187-483c-4c0e-8e28-408619fb1fdd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-550", "https://img-cdn.heureka.group/v1/5940e4ea-167e-4b89-8adf-4c22fc290531.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-b12-650", "https://img-cdn.heureka.group/v1/3acba0d4-bd2b-5787-bb8e-90dccb3abc3e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-cx650", "https://img-cdn.heureka.group/v1/3760af56-bb8e-4679-a95a-a5817ad59889.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-gx750", "https://img-cdn.heureka.group/v1/5e6b501b-2d72-4cdf-9536-6912b36177d6.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-loki-1000", "https://img-cdn.heureka.group/v1/ce2e3e98-e9d9-411d-ae26-d91bacdd402c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-mwe-650", "https://img-cdn.heureka.group/v1/a0ff6e5f-6ca8-469a-bb73-8dddadb174f3.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-purepower-850", "https://img-cdn.heureka.group/v1/5940e4ea-167e-4b89-8adf-4c22fc290531.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-rm750e", "https://img-cdn.heureka.group/v1/97d238e8-a9e7-41e4-8007-d80cda76269b.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-rm850x-shift", "https://img-cdn.heureka.group/v1/b72fe9fe-c06d-44d7-94ee-34f18870c66d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-vertex-1000", "https://img-cdn.heureka.group/v1/5e6b501b-2d72-4cdf-9536-6912b36177d6.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-corsair-rgb-32", "https://img-cdn.heureka.group/v1/8739715d-5fe1-42e8-87cc-590d405ee0fd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-crucial-48", "https://img-cdn.heureka.group/v1/d65e3b32-e288-43ee-bb27-5a85808b6e69.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-ddr4-16-3200", "https://img-cdn.heureka.group/v1/dc917999-811d-476e-8816-c9789f1b7b22.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-ddr4-32", "https://img-cdn.heureka.group/v1/1842d807-76b9-48bc-b22e-8b64b28f025c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-ddr5-32", "https://img-cdn.heureka.group/v1/dc1e7a91-8929-42f6-8818-5b8368d50a4d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-ddr5-32-5600", "https://img-cdn.heureka.group/v1/d941e0e1-2d63-4e52-880b-a8989471ae51.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-dominator-64", "https://img-cdn.heureka.group/v1/aa3e7200-5c3c-46a1-b194-25e4f84ea694.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-renegade-64", "https://img-cdn.heureka.group/v1/0d024832-f4d9-4eb3-9cfa-1952e208e65e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-ripjaws-ddr4-32", "https://img-cdn.heureka.group/v1/ab4d587b-adc2-4517-b2c3-5177799f29cb.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-z5-neo-32", "https://img-cdn.heureka.group/v1/a6a73201-3634-4953-9d60-d93cfa2a9162.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-870-evo-2tb", "https://img-cdn.heureka.group/v1/f1d0e949-93fb-43ae-a90c-1bb41208729b.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-990-evo-1tb", "https://img-cdn.heureka.group/v1/6fd2cde6-0daf-4990-bd8f-28ad07e52e40.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-990-pro-2tb", "https://img-cdn.heureka.group/v1/148d845b-b634-4668-a1a9-b6808d8e78ab.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-kc3000-2tb", "https://img-cdn.heureka.group/v1/848a777e-7fdb-4878-9ceb-d6922f2a25ed.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-nv2-500", "https://img-cdn.heureka.group/v1/24ab19d8-3897-5c5d-b27b-44e186b56029.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-p3plus-1tb", "https://img-cdn.heureka.group/v1/72c67c10-e512-4432-bcff-2e73bf70cd49.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-p3plus-2tb", "https://img-cdn.heureka.group/v1/72c67c10-e512-4432-bcff-2e73bf70cd49.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-sn580-1tb", "https://img-cdn.heureka.group/v1/caa1763b-e8e8-5309-ba7a-75423e2a3602.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-sn850x-2tb", "https://img-cdn.heureka.group/v1/57631ee9-d923-43b5-bc62-f8f888ff9004.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3950x", "https://img-cdn.heureka.group/v1/94484d7b-e23c-52ec-be5e-35abe599d115.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3900x", "https://img-cdn.heureka.group/v1/e60f1c6f-bc77-507f-b127-afd6a7054051.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3800x", "https://img-cdn.heureka.group/v1/5da81540-0454-46a8-859b-496a26cdc9b8.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3700x", "https://img-cdn.heureka.group/v1/701b1208-dcef-5494-a642-6e205d0033f0.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3600x", "https://img-cdn.heureka.group/v1/079fa32b-eb09-551a-ab3c-ddef0fd39c1a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3600", "https://img-cdn.heureka.group/v1/5ea41c8f-ed85-5189-a860-3017b431afb3.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3300x", "https://img-cdn.heureka.group/v1/c7d8ce77-a2ec-5867-9cf6-ce3353074cf1.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3100", "https://img-cdn.heureka.group/v1/091c8e9b-3263-4d2c-b915-a93d4f9b5f9c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3400g", "https://img-cdn.heureka.group/v1/a80ff331-dd8c-4c80-b79f-895836346dba.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-3200g", "https://img-cdn.heureka.group/v1/b0a5ef1d-729d-4828-8005-86e64c84644a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5950x", "https://img-cdn.heureka.group/v1/65094605-28c6-45f7-826d-5a8feb0e93f6.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5900x", "https://img-cdn.heureka.group/v1/86f12c03-6958-4563-bfa3-80596960d4d0.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5800x3d", "https://img-cdn.heureka.group/v1/280724d5-37d9-484a-9e60-ea1b3590dddb.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5800x", "https://img-cdn.heureka.group/v1/a17c60a9-33f1-4320-85cf-bdb0ff50ed98.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5700x3d", "https://img-cdn.heureka.group/v1/280724d5-37d9-484a-9e60-ea1b3590dddb.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5700x", "https://img-cdn.heureka.group/v1/73c3da72-f0b4-4526-b943-97bbf595a7e9.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5600x", "https://img-cdn.heureka.group/v1/968a305d-7ef0-4e81-864f-82fe53450a16.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5500", "https://img-cdn.heureka.group/v1/3f66b6e7-2ef0-4760-8638-5124179a8bca.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5700g", "https://img-cdn.heureka.group/v1/55a2a658-cef4-43c4-9c69-f75b4bb0f239.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-5600g", "https://img-cdn.heureka.group/v1/6e6af4dc-3c20-4eb0-b6dc-a217abea9bc3.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7950x3d", "https://img-cdn.heureka.group/v1/34146eaf-f70d-5a8a-8280-b19ae42b251b.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7950x", "https://img-cdn.heureka.group/v1/1e271cb3-ae92-44c2-a583-d3f773510fbc.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7900x3d", "https://img-cdn.heureka.group/v1/61daf2f9-ab23-47c8-a135-b45bc4f91acd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7900x", "https://img-cdn.heureka.group/v1/72284f12-7232-4e4e-925f-09feea7b1c83.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7900", "https://img-cdn.heureka.group/v1/72284f12-7232-4e4e-925f-09feea7b1c83.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7700x", "https://img-cdn.heureka.group/v1/6408bf17-f0ba-4b37-b041-5f8c3a936ed8.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7600x", "https://img-cdn.heureka.group/v1/4ae5e5d5-a05a-4023-833f-9920e2aec263.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-7500f", "https://img-cdn.heureka.group/v1/ecd20d66-e89d-4261-b945-936b3e08d5fe.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-8700g", "https://img-cdn.heureka.group/v1/ca71a75b-b420-4dff-be07-95d958b679a9.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-8600g", "https://img-cdn.heureka.group/v1/9ccfac07-3574-4f35-98d0-c1bccc1e6252.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-8500g", "https://img-cdn.heureka.group/v1/2530f40a-790a-45c6-b2b3-29fb3a735df7.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-8700f", "https://img-cdn.heureka.group/v1/61ff8c6a-81ac-521f-97dc-66203c274320.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-8400f", "https://img-cdn.heureka.group/v1/29f89435-4967-5760-b35f-8e22684b7966.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-9950x", "https://img-cdn.heureka.group/v1/7b60e147-e8bf-421e-b233-349c1826526e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-9800x3d", "https://img-cdn.heureka.group/v1/2194bafa-f6d0-48ff-ba83-ea65fd2aa744.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-14900k", "https://img-cdn.heureka.group/v1/318b2069-37c8-43c8-b2a0-23c7e949da11.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-14700k", "https://img-cdn.heureka.group/v1/aaaff15c-ad40-43cf-a962-3089cdebd1af.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-13900k", "https://img-cdn.heureka.group/v1/3a01e256-9993-48bb-b658-79cc53f92cec.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-13700k", "https://img-cdn.heureka.group/v1/8d7f7101-d9ba-45d3-b599-335e3ac8f634.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-13600k", "https://img-cdn.heureka.group/v1/34d7a821-f2c0-5e7c-b1db-e1d2a49589f2.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-13400f", "https://img-cdn.heureka.group/v1/b66a0347-ea28-4aa2-b8f3-63be87bac038.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-12900k", "https://img-cdn.heureka.group/fe/hasty-images/latest/brand/pazaruvaj/logo.svg");
        SEED_IMAGES.put("seed-cpu-12700k", "https://img-cdn.heureka.group/v1/248e7c76-c764-46f3-bcfc-d287e5ea93cf.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-12600k", "https://img-cdn.heureka.group/v1/6670e415-29e7-498b-a33e-77cc62c86e32.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-12400f", "https://img-cdn.heureka.group/v1/25a7f04b-7fc4-456e-a4bb-a77566b24331.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-12100f", "https://img-cdn.heureka.group/v1/bec10488-78d2-4a2f-b488-036e00b29ebc.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-285k", "https://img-cdn.heureka.group/v1/9dd3d2d8-46bb-4c90-9b48-2b214399aa5f.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cpu-245k", "https://img-cdn.heureka.group/v1/4ebe7722-81dd-41db-9585-3b4ed266e068.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b450-tomahawk-max", "https://img-cdn.heureka.group/v1/0bf71b9e-5023-4947-bd1a-7a94ff417fbd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b550-aorus-elite", "https://img-cdn.heureka.group/v1/109812e6-d3b4-4e66-af23-20ffe2030a7d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b550-f-gaming", "https://img-cdn.heureka.group/v1/ea0ae54f-9266-42d5-b2a4-0e325e7a4a35.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b450m-hdv", "https://img-cdn.heureka.group/v1/5d32a19e-b09b-4101-8bfc-544f0aa655e5.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-x670e-e-gaming", "https://img-cdn.heureka.group/v1/86ad37ee-1a86-5f8d-9344-194745d5417d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b650m-aorus-elite", "https://img-cdn.heureka.group/v1/bd895a88-4a7f-42c2-81f0-130abebac16d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b650-s-wifi", "https://img-cdn.heureka.group/v1/70c94a72-c9c5-45fb-8eed-2ee34bc282a0.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-h610m-k-d4", "https://img-cdn.heureka.group/v1/c846c88d-fde9-5852-87f7-18e802b9dc79.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b760-tomahawk", "https://img-cdn.heureka.group/v1/1bbc4a1d-ef2f-4456-af85-7583fbf485fa.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-b760m-ds3h-d4", "https://img-cdn.heureka.group/v1/f46f9bae-9f9a-41de-a24b-67d2178f6686.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-z890-gaming-plus", "https://img-cdn.heureka.group/v1/68c4fcf3-2fd4-5768-b57a-6c64d3751ea4.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-mb-z890-hero", "https://img-cdn.heureka.group/v1/87bdcf7c-41fb-5744-ad29-e38a31f7cf83.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-lpx-16-3200", "https://img-cdn.heureka.group/v1/22f0e997-e87a-45b0-93f2-e17ad9d54916.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-aegis-16-3200", "https://img-cdn.heureka.group/v1/3fd1bf4a-f448-4def-ac25-17c8a09829c1.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-fury-rgb-32-3200", "https://img-cdn.heureka.group/v1/d2c8b772-5190-4e6a-a3fd-57cca8257e3d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-vulcan-16-3600", "https://img-cdn.heureka.group/v1/d8a7a174-2b0b-41be-b1e1-f6cbb46e67be.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-flare-32-6000", "https://img-cdn.heureka.group/v1/930d1443-b6f2-4e45-a41b-7818a914a8e6.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-corsair-32-5200", "https://img-cdn.heureka.group/v1/110c881e-560e-4e3b-9ff0-736fd24fcb0e.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-thor-32-6000", "https://img-cdn.heureka.group/v1/add80e19-40c8-435b-b16e-dcaac6d49c28.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-viper-32-6400", "https://img-cdn.heureka.group/v1/ed61bff4-011e-4a21-b23d-e7b585b3ae97.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ram-renegade-48-6400", "https://img-cdn.heureka.group/v1/b49f5892-2869-417a-93a1-ca4f7f64946f.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-980-pro-1tb", "https://img-cdn.heureka.group/v1/ae26f223-7cf1-4f0f-a83a-6cc6b12999f2.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-p3-1tb", "https://img-cdn.heureka.group/v1/1c45e5ea-b205-4299-91f0-a3a7edc2e4e6.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-nm790-2tb", "https://img-cdn.heureka.group/v1/1d42d1e3-071b-4773-ab9b-2c7f0b0a2288.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-sn770-1tb", "https://img-cdn.heureka.group/v1/59b1e940-c452-4f17-a37d-d32ef009b525.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-nv2-2tb", "https://img-cdn.heureka.group/v1/b99601c5-9355-5a60-a9a4-03e65e5567ed.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-990-pro-4tb", "https://img-cdn.heureka.group/v1/f7e9221f-33ab-4f95-b406-9c3776a86a85.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-mx500-1tb", "https://img-cdn.heureka.group/v1/67bfde91-77ce-43ee-99fc-cc0912e7b5df.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-ssd-a400-480gb", "https://img-cdn.heureka.group/v1/329a6b93-2970-405b-b730-581eec359acd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-hdd-blue-2tb", "https://img-cdn.heureka.group/v1/07b35b92-70bf-46d0-9d98-7db4051aa821.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-hdd-ironwolf-8tb", "https://img-cdn.heureka.group/v1/eea1c3c3-9302-4b23-b11e-47125ba057ae.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-rm850x-gold", "https://img-cdn.heureka.group/v1/06ac0b3e-a94b-45db-b0a6-2cd66daeee37.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-a850gl", "https://img-cdn.heureka.group/v1/efe06971-71c2-5c12-99b0-f48cc0d88104.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-sp10-750", "https://img-cdn.heureka.group/v1/53865f93-ebc6-5e1d-ace8-13eb02a2430c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-gx850-gold", "https://img-cdn.heureka.group/v1/db9ae8da-d742-5b33-bb00-f7111b63eee5.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-rm1000x-shift", "https://img-cdn.heureka.group/v1/6a4cf837-5d1f-57b5-9492-7edcc5e3f17a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-a650bn", "https://img-cdn.heureka.group/v1/ceb47229-a862-4f26-92d9-d386aacaf9bd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-evga-750gt", "https://img-cdn.heureka.group/v1/20324243-55d9-465b-bf9f-1957ebe9670b.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-psu-hydro-g-1000", "https://img-cdn.heureka.group/v1/4f3b580c-2f28-4f75-8304-1f544c15229d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-o11d-evo", "https://img-cdn.heureka.group/v1/d27c12e1-23bf-40f5-9196-61b80e860174.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-h9-flow", "https://img-cdn.heureka.group/v1/c3c5f6fe-e224-439d-9575-dca532d1aabd.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-3000d", "https://img-cdn.heureka.group/v1/bcbf1c0e-0ff3-496e-9564-318f978bfa5d.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-terra", "https://img-cdn.heureka.group/v1/029b6670-d9c4-477d-93d4-e614f9ca5e8a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-meshify-2-compact", "https://img-cdn.heureka.group/v1/95dd163b-1cfd-46af-889e-3130b1a4962c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-ap201", "https://img-cdn.heureka.group/v1/dd202448-98c8-5e16-8c4f-4fc8ce228bfc.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-air903-max", "https://img-cdn.heureka.group/v1/95f20b7f-5eb5-58ab-87d5-8c9458e6d425.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-case-ch370", "https://img-cdn.heureka.group/v1/7c57408e-20ae-4299-ae85-e1a143fee645.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-pa120-se", "https://img-cdn.heureka.group/v1/49aff46f-5f63-5997-a11a-1bfaac41323f.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-u12s-redux", "https://img-cdn.heureka.group/v1/975e8647-e55a-4ee2-be77-58ffe677677c.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-lf3-280", "https://img-cdn.heureka.group/v1/b81aefd9-f6a1-4431-b290-6cf26fac527a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-lf3-420", "https://img-cdn.heureka.group/v1/d41d0200-e5ec-54c9-8fc3-af7aa0b0be1a.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-kraken-elite-360", "https://img-cdn.heureka.group/v1/88a4fbb6-e230-5156-929b-42e6cfa3bbe1.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-ax120-se", "https://img-cdn.heureka.group/v1/6c89b17b-5f2e-5f33-ba4d-ec37a6bb6d24.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-pure-loop-240", "https://img-cdn.heureka.group/v1/923e6d14-9948-4acc-93b4-5982e1a87c29.jpg?width=400&height=400");
        SEED_IMAGES.put("seed-cooler-lt720-360", "https://img-cdn.heureka.group/v1/c9405158-0179-493a-9fa0-7e75f8814144.jpg?width=400&height=400");
    }

    private final SeedProperties seedProperties;
    private final ProductRepository productRepository;
    private final MerchantRepository merchantRepository;
    private final PriceSnapshotRepository priceSnapshotRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SampleCatalogLoader(
            SeedProperties seedProperties,
            ProductRepository productRepository,
            MerchantRepository merchantRepository,
            PriceSnapshotRepository priceSnapshotRepository,
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.seedProperties = seedProperties;
        this.productRepository = productRepository;
        this.merchantRepository = merchantRepository;
        this.priceSnapshotRepository = priceSnapshotRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!userRepository.existsByEmailIgnoreCase("user@example.com")) {
            AppUser testUser = new AppUser(
                    "user@example.com",
                    passwordEncoder.encode("password"),
                    "Test User"
            );
            userRepository.save(testUser);
        }

        if (!seedProperties.enabled()) {
            return;
        }

        Merchant pazaruvaj = merchant(SourceType.PAZARUVAJ, "Pazaruvaj", "https://www.pazaruvaj.com/");
        Merchant plasico = merchant(SourceType.PLASICO, "Plasico", "https://plasico.bg/");
        Merchant jar = merchant(SourceType.JAR_COMPUTERS, "JAR Computers", "https://www.jarcomputers.com/");

        seedAll(List.of(
                part(PartCategory.CPU, "AMD Ryzen 5 5600", "AMD", "Ryzen 5 5600", "seed-cpu-5600", 21900, jar, map("socket", "AM4", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 5 7600", "AMD", "Ryzen 5 7600", "seed-cpu-7600", 38999, pazaruvaj, map("socket", "AM5", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 5 9600X", "AMD", "Ryzen 5 9600X", "seed-cpu-9600x", 52900, plasico, map("socket", "AM5", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 7 7700", "AMD", "Ryzen 7 7700", "seed-cpu-7700", 51900, pazaruvaj, map("socket", "AM5", "tdp_watts", "65", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 7 7800X3D", "AMD", "Ryzen 7 7800X3D", "seed-cpu-7800x3d", 67999, plasico, map("socket", "AM5", "tdp_watts", "120", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 7 9700X", "AMD", "Ryzen 7 9700X", "seed-cpu-9700x", 71900, jar, map("socket", "AM5", "tdp_watts", "65", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 9 9900X", "AMD", "Ryzen 9 9900X", "seed-cpu-9900x", 89900, plasico, map("socket", "AM5", "tdp_watts", "120", "cores", "12")),
                part(PartCategory.CPU, "Intel Core i5-14400F", "Intel", "Core i5-14400F", "seed-cpu-14400f", 32900, jar, map("socket", "LGA1700", "tdp_watts", "148", "cores", "10")),
                part(PartCategory.CPU, "Intel Core i5-14600K", "Intel", "Core i5-14600K", "seed-cpu-14600k", 57900, jar, map("socket", "LGA1700", "tdp_watts", "181", "cores", "14")),
                part(PartCategory.CPU, "Intel Core Ultra 7 265K", "Intel", "Core Ultra 7 265K", "seed-cpu-265k", 75900, pazaruvaj, map("socket", "LGA1851", "tdp_watts", "250", "cores", "20")),
                part(PartCategory.CPU, "AMD Ryzen 9 3950X", "AMD", "Ryzen 9 3950X", "seed-cpu-3950x", 35009, jar, map("socket", "AM4", "tdp_watts", "105", "cores", "16")),
                part(PartCategory.CPU, "AMD Ryzen 9 3900X", "AMD", "Ryzen 9 3900X", "seed-cpu-3900x", 66303, pazaruvaj, map("socket", "AM4", "tdp_watts", "105", "cores", "12")),
                part(PartCategory.CPU, "AMD Ryzen 7 3800X", "AMD", "Ryzen 7 3800X", "seed-cpu-3800x", 35009, plasico, map("socket", "AM4", "tdp_watts", "105", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 7 3700X", "AMD", "Ryzen 7 3700X", "seed-cpu-3700x", 22000, jar, map("socket", "AM4", "tdp_watts", "65", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 5 3600X", "AMD", "Ryzen 5 3600X", "seed-cpu-3600x", 43419, pazaruvaj, map("socket", "AM4", "tdp_watts", "95", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 5 3600", "AMD", "Ryzen 5 3600", "seed-cpu-3600", 80901, plasico, map("socket", "AM4", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 3 3300X", "AMD", "Ryzen 3 3300X", "seed-cpu-3300x", 13000, jar, map("socket", "AM4", "tdp_watts", "65", "cores", "4")),
                part(PartCategory.CPU, "AMD Ryzen 3 3100", "AMD", "Ryzen 3 3100", "seed-cpu-3100", 22490, pazaruvaj, map("socket", "AM4", "tdp_watts", "65", "cores", "4")),
                part(PartCategory.CPU, "AMD Ryzen 5 3400G", "AMD", "Ryzen 5 3400G", "seed-cpu-3400g", 12199, plasico, map("socket", "AM4", "tdp_watts", "65", "cores", "4")),
                part(PartCategory.CPU, "AMD Ryzen 3 3200G", "AMD", "Ryzen 3 3200G", "seed-cpu-3200g", 11101, jar, map("socket", "AM4", "tdp_watts", "65", "cores", "4")),
                part(PartCategory.CPU, "AMD Ryzen 9 5950X", "AMD", "Ryzen 9 5950X", "seed-cpu-5950x", 66303, pazaruvaj, map("socket", "AM4", "tdp_watts", "105", "cores", "16")),
                part(PartCategory.CPU, "AMD Ryzen 9 5900X", "AMD", "Ryzen 9 5900X", "seed-cpu-5900x", 76547, plasico, map("socket", "AM4", "tdp_watts", "105", "cores", "12")),
                part(PartCategory.CPU, "AMD Ryzen 7 5800X3D", "AMD", "Ryzen 7 5800X3D", "seed-cpu-5800x3d", 50265, jar, map("socket", "AM4", "tdp_watts", "105", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 7 5800X", "AMD", "Ryzen 7 5800X", "seed-cpu-5800x", 40877, pazaruvaj, map("socket", "AM4", "tdp_watts", "105", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 7 5700X3D", "AMD", "Ryzen 7 5700X3D", "seed-cpu-5700x3d", 50265, plasico, map("socket", "AM4", "tdp_watts", "105", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 7 5700X", "AMD", "Ryzen 7 5700X", "seed-cpu-5700x", 31098, jar, map("socket", "AM4", "tdp_watts", "65", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 5 5600X", "AMD", "Ryzen 5 5600X", "seed-cpu-5600x", 26247, pazaruvaj, map("socket", "AM4", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 5 5500", "AMD", "Ryzen 5 5500", "seed-cpu-5500", 16501, plasico, map("socket", "AM4", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 7 5700G", "AMD", "Ryzen 7 5700G", "seed-cpu-5700g", 32126, jar, map("socket", "AM4", "tdp_watts", "65", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 5 5600G", "AMD", "Ryzen 5 5600G", "seed-cpu-5600g", 33054, pazaruvaj, map("socket", "AM4", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 9 7950X3D", "AMD", "Ryzen 9 7950X3D", "seed-cpu-7950x3d", 95000, plasico, map("socket", "AM5", "tdp_watts", "120", "cores", "16")),
                part(PartCategory.CPU, "AMD Ryzen 9 7950X", "AMD", "Ryzen 9 7950X", "seed-cpu-7950x", 115198, jar, map("socket", "AM5", "tdp_watts", "170", "cores", "16")),
                part(PartCategory.CPU, "AMD Ryzen 9 7900X3D", "AMD", "Ryzen 9 7900X3D", "seed-cpu-7900x3d", 102073, pazaruvaj, map("socket", "AM5", "tdp_watts", "120", "cores", "12")),
                part(PartCategory.CPU, "AMD Ryzen 9 7900X", "AMD", "Ryzen 9 7900X", "seed-cpu-7900x", 55964, plasico, map("socket", "AM5", "tdp_watts", "170", "cores", "12")),
                part(PartCategory.CPU, "AMD Ryzen 9 7900", "AMD", "Ryzen 9 7900", "seed-cpu-7900", 55964, jar, map("socket", "AM5", "tdp_watts", "65", "cores", "12")),
                part(PartCategory.CPU, "AMD Ryzen 7 7700X", "AMD", "Ryzen 7 7700X", "seed-cpu-7700x", 38921, pazaruvaj, map("socket", "AM5", "tdp_watts", "105", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 5 7600X", "AMD", "Ryzen 5 7600X", "seed-cpu-7600x", 31098, plasico, map("socket", "AM5", "tdp_watts", "105", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 5 7500F", "AMD", "Ryzen 5 7500F", "seed-cpu-7500f", 23468, jar, map("socket", "AM5", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 7 8700G", "AMD", "Ryzen 7 8700G", "seed-cpu-8700g", 46744, pazaruvaj, map("socket", "AM5", "tdp_watts", "65", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 5 8600G", "AMD", "Ryzen 5 8600G", "seed-cpu-8600g", 31098, plasico, map("socket", "AM5", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 5 8500G", "AMD", "Ryzen 5 8500G", "seed-cpu-8500g", 27186, jar, map("socket", "AM5", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 7 8700F", "AMD", "Ryzen 7 8700F", "seed-cpu-8700f", 29337, pazaruvaj, map("socket", "AM5", "tdp_watts", "65", "cores", "8")),
                part(PartCategory.CPU, "AMD Ryzen 5 8400F", "AMD", "Ryzen 5 8400F", "seed-cpu-8400f", 24643, plasico, map("socket", "AM5", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "AMD Ryzen 9 9950X", "AMD", "Ryzen 9 9950X", "seed-cpu-9950x", 115198, jar, map("socket", "AM5", "tdp_watts", "170", "cores", "16")),
                part(PartCategory.CPU, "AMD Ryzen 7 9800X3D", "AMD", "Ryzen 7 9800X3D", "seed-cpu-9800x3d", 79993, pazaruvaj, map("socket", "AM5", "tdp_watts", "120", "cores", "8")),
                part(PartCategory.CPU, "Intel Core i9-14900K", "Intel", "Core i9-14900K", "seed-cpu-14900k", 98855, plasico, map("socket", "LGA1700", "tdp_watts", "125", "cores", "24")),
                part(PartCategory.CPU, "Intel Core i7-14700K", "Intel", "Core i7-14700K", "seed-cpu-14700k", 70944, jar, map("socket", "LGA1700", "tdp_watts", "125", "cores", "20")),
                part(PartCategory.CPU, "Intel Core i9-13900K", "Intel", "Core i9-13900K", "seed-cpu-13900k", 106900, pazaruvaj, map("socket", "LGA1700", "tdp_watts", "125", "cores", "24")),
                part(PartCategory.CPU, "Intel Core i7-13700K", "Intel", "Core i7-13700K", "seed-cpu-13700k", 71900, plasico, map("socket", "LGA1700", "tdp_watts", "125", "cores", "16")),
                part(PartCategory.CPU, "Intel Core i5-13600K", "Intel", "Core i5-13600K", "seed-cpu-13600k", 49637, jar, map("socket", "LGA1700", "tdp_watts", "125", "cores", "14")),
                part(PartCategory.CPU, "Intel Core i5-13400F", "Intel", "Core i5-13400F", "seed-cpu-13400f", 36965, pazaruvaj, map("socket", "LGA1700", "tdp_watts", "65", "cores", "10")),
                part(PartCategory.CPU, "Intel Core i9-12900K", "Intel", "Core i9-12900K", "seed-cpu-12900k", 22000, plasico, map("socket", "LGA1700", "tdp_watts", "125", "cores", "16")),
                part(PartCategory.CPU, "Intel Core i7-12700K", "Intel", "Core i7-12700K", "seed-cpu-12700k", 52913, jar, map("socket", "LGA1700", "tdp_watts", "125", "cores", "12")),
                part(PartCategory.CPU, "Intel Core i5-12600K", "Intel", "Core i5-12600K", "seed-cpu-12600k", 44789, pazaruvaj, map("socket", "LGA1700", "tdp_watts", "125", "cores", "10")),
                part(PartCategory.CPU, "Intel Core i5-12400F", "Intel", "Core i5-12400F", "seed-cpu-12400f", 28506, plasico, map("socket", "LGA1700", "tdp_watts", "65", "cores", "6")),
                part(PartCategory.CPU, "Intel Core i3-12100F", "Intel", "Core i3-12100F", "seed-cpu-12100f", 17209, jar, map("socket", "LGA1700", "tdp_watts", "58", "cores", "4")),
                part(PartCategory.CPU, "Intel Core Ultra 9 285K", "Intel", "Core Ultra 9 285K", "seed-cpu-285k", 109331, pazaruvaj, map("socket", "LGA1851", "tdp_watts", "125", "cores", "24")),
                part(PartCategory.CPU, "Intel Core Ultra 5 245K", "Intel", "Core Ultra 5 245K", "seed-cpu-245k", 35236, plasico, map("socket", "LGA1851", "tdp_watts", "125", "cores", "14")),

                part(PartCategory.MOTHERBOARD, "MSI MAG B650 TOMAHAWK WIFI", "MSI", "MAG B650 TOMAHAWK WIFI", "seed-mb-b650-tomahawk", 38900, pazaruvaj, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "6400", "max_memory_gb", "192")),
                part(PartCategory.MOTHERBOARD, "ASUS TUF GAMING B650-PLUS WIFI", "ASUS", "TUF GAMING B650-PLUS WIFI", "seed-mb-b650-tuf", 41900, plasico, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "6400", "max_memory_gb", "128")),
                part(PartCategory.MOTHERBOARD, "Gigabyte B650 AORUS ELITE AX V2", "Gigabyte", "B650 AORUS ELITE AX V2", "seed-mb-b650-aorus", 42900, jar, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "8000", "max_memory_gb", "192")),
                part(PartCategory.MOTHERBOARD, "ASRock B650M Pro RS WiFi", "ASRock", "B650M Pro RS WiFi", "seed-mb-b650m-pro-rs", 31900, pazaruvaj, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "Micro-ATX", "max_memory_speed_mhz", "7200", "max_memory_gb", "192")),
                part(PartCategory.MOTHERBOARD, "MSI B650M GAMING PLUS WIFI", "MSI", "B650M GAMING PLUS WIFI", "seed-mb-b650m-gaming-plus", 29900, plasico, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "Micro-ATX", "max_memory_speed_mhz", "7200", "max_memory_gb", "192")),
                part(PartCategory.MOTHERBOARD, "ASUS PRIME B760M-K D4", "ASUS", "PRIME B760M-K D4", "seed-mb-b760m-d4", 22900, jar, map("socket", "LGA1700", "memory_type", "DDR4", "form_factor", "Micro-ATX", "max_memory_speed_mhz", "5333", "max_memory_gb", "64")),
                part(PartCategory.MOTHERBOARD, "MSI PRO B760-P WIFI DDR4", "MSI", "PRO B760-P WIFI DDR4", "seed-mb-b760-p-wifi-ddr4", 29900, pazaruvaj, map("socket", "LGA1700", "memory_type", "DDR4", "form_factor", "ATX", "max_memory_speed_mhz", "4800", "max_memory_gb", "128")),
                part(PartCategory.MOTHERBOARD, "Gigabyte Z790 AORUS ELITE AX", "Gigabyte", "Z790 AORUS ELITE AX", "seed-mb-z790-aorus", 52900, plasico, map("socket", "LGA1700", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "7600", "max_memory_gb", "192")),
                part(PartCategory.MOTHERBOARD, "ASUS ROG STRIX Z790-F GAMING WIFI II", "ASUS", "ROG STRIX Z790-F GAMING WIFI II", "seed-mb-z790-f-ii", 78900, jar, map("socket", "LGA1700", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "8000", "max_memory_gb", "192")),
                part(PartCategory.MOTHERBOARD, "MSI MAG X870 TOMAHAWK WIFI", "MSI", "MAG X870 TOMAHAWK WIFI", "seed-mb-x870-tomahawk", 64900, pazaruvaj, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "8400", "max_memory_gb", "256")),

                part(PartCategory.RAM, "Kingston Fury Beast 16GB DDR4-3200", "Kingston", "Fury Beast 16GB DDR4-3200", "seed-ram-ddr4-16-3200", 7900, jar, map("memory_type", "DDR4", "capacity", "16GB", "speed_mhz", "3200")),
                part(PartCategory.RAM, "Corsair Vengeance LPX 32GB DDR4-3600", "Corsair", "Vengeance LPX 32GB DDR4-3600", "seed-ram-ddr4-32", 15500, pazaruvaj, map("memory_type", "DDR4", "capacity", "32GB", "speed_mhz", "3600")),
                part(PartCategory.RAM, "G.Skill Ripjaws V 32GB DDR4-3600", "G.Skill", "Ripjaws V 32GB DDR4-3600", "seed-ram-ripjaws-ddr4-32", 14900, plasico, map("memory_type", "DDR4", "capacity", "32GB", "speed_mhz", "3600")),
                part(PartCategory.RAM, "Kingston Fury Beast 32GB DDR5-5600", "Kingston", "Fury Beast 32GB DDR5-5600", "seed-ram-ddr5-32-5600", 18900, jar, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "5600")),
                part(PartCategory.RAM, "Kingston Fury Beast 32GB DDR5-6000", "Kingston", "Fury Beast 32GB DDR5-6000", "seed-ram-ddr5-32", 21900, plasico, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "6000")),
                part(PartCategory.RAM, "G.Skill Trident Z5 Neo 32GB DDR5-6000", "G.Skill", "Trident Z5 Neo 32GB DDR5-6000", "seed-ram-z5-neo-32", 25900, pazaruvaj, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "6000")),
                part(PartCategory.RAM, "Corsair Vengeance RGB 32GB DDR5-6000", "Corsair", "Vengeance RGB 32GB DDR5-6000", "seed-ram-corsair-rgb-32", 24900, plasico, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "6000")),
                part(PartCategory.RAM, "Crucial Pro 48GB DDR5-5600", "Crucial", "Pro 48GB DDR5-5600", "seed-ram-crucial-48", 29900, jar, map("memory_type", "DDR5", "capacity", "48GB", "speed_mhz", "5600")),
                part(PartCategory.RAM, "Kingston Fury Renegade 64GB DDR5-6000", "Kingston", "Fury Renegade 64GB DDR5-6000", "seed-ram-renegade-64", 45900, pazaruvaj, map("memory_type", "DDR5", "capacity", "64GB", "speed_mhz", "6000")),
                part(PartCategory.RAM, "Corsair Dominator Titanium 64GB DDR5-6600", "Corsair", "Dominator Titanium 64GB DDR5-6600", "seed-ram-dominator-64", 63900, plasico, map("memory_type", "DDR5", "capacity", "64GB", "speed_mhz", "6600")),

                part(PartCategory.GPU, "ASUS Dual GeForce RTX 4060 OC 8GB", "ASUS", "Dual GeForce RTX 4060 OC 8GB", "seed-gpu-rtx4060", 60900, jar, map("tdp_watts", "115", "recommended_psu_watts", "550", "memory", "8GB")),
                part(PartCategory.GPU, "Sapphire Pulse Radeon RX 7600 XT 16GB", "Sapphire", "Pulse Radeon RX 7600 XT 16GB", "seed-gpu-rx7600xt", 69900, plasico, map("tdp_watts", "165", "recommended_psu_watts", "550", "memory", "16GB")),
                part(PartCategory.GPU, "Gigabyte GeForce RTX 4060 Ti Eagle 8GB", "Gigabyte", "GeForce RTX 4060 Ti Eagle 8GB", "seed-gpu-rtx4060ti", 79900, pazaruvaj, map("tdp_watts", "160", "recommended_psu_watts", "550", "memory", "8GB")),
                part(PartCategory.GPU, "Sapphire Pulse Radeon RX 7700 XT 12GB", "Sapphire", "Pulse Radeon RX 7700 XT 12GB", "seed-gpu-rx7700xt", 89900, jar, map("tdp_watts", "245", "recommended_psu_watts", "700", "memory", "12GB")),
                part(PartCategory.GPU, "Sapphire Pulse Radeon RX 7800 XT 16GB", "Sapphire", "Pulse Radeon RX 7800 XT 16GB", "seed-gpu-7800xt", 104900, plasico, map("tdp_watts", "263", "recommended_psu_watts", "700", "memory", "16GB")),
                part(PartCategory.GPU, "ASUS Dual GeForce RTX 4070 Super 12GB", "ASUS", "Dual GeForce RTX 4070 Super 12GB", "seed-gpu-rtx4070super", 129900, pazaruvaj, map("tdp_watts", "220", "recommended_psu_watts", "650", "memory", "12GB")),
                part(PartCategory.GPU, "Gigabyte GeForce RTX 5070 Windforce OC 12GB", "Gigabyte", "GeForce RTX 5070 Windforce OC 12GB", "seed-gpu-rtx5070", 139900, jar, map("tdp_watts", "250", "recommended_psu_watts", "650", "memory", "12GB")),
                part(PartCategory.GPU, "PowerColor Hellhound Radeon RX 9070 XT 16GB", "PowerColor", "Hellhound Radeon RX 9070 XT 16GB", "seed-gpu-rx9070xt", 149900, plasico, map("tdp_watts", "304", "recommended_psu_watts", "750", "memory", "16GB")),
                part(PartCategory.GPU, "MSI GeForce RTX 4070 Ti Super Ventus 16GB", "MSI", "GeForce RTX 4070 Ti Super Ventus 16GB", "seed-gpu-rtx4070ti-super", 169900, pazaruvaj, map("tdp_watts", "285", "recommended_psu_watts", "700", "memory", "16GB")),
                part(PartCategory.GPU, "ASUS TUF Gaming GeForce RTX 5080 OC 16GB", "ASUS", "TUF Gaming GeForce RTX 5080 OC 16GB", "seed-gpu-rtx5080", 269900, jar, map("tdp_watts", "360", "recommended_psu_watts", "850", "memory", "16GB")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 2080 Ti", "NVIDIA", "GeForce RTX 2080 Ti", "seed-gpu-rtx2080ti", 272993, jar, map("tdp_watts", "250", "recommended_psu_watts", "650", "memory", "11GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 2080 Super", "NVIDIA", "GeForce RTX 2080 Super", "seed-gpu-rtx2080super", 272993, pazaruvaj, map("tdp_watts", "250", "recommended_psu_watts", "650", "memory", "8GB", "power_connector", "8-pin + 6-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 2080", "NVIDIA", "GeForce RTX 2080", "seed-gpu-rtx2080", 272993, plasico, map("tdp_watts", "215", "recommended_psu_watts", "650", "memory", "8GB", "power_connector", "8-pin + 6-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 2070 Super", "NVIDIA", "GeForce RTX 2070 Super", "seed-gpu-rtx2070super", 53855, jar, map("tdp_watts", "215", "recommended_psu_watts", "650", "memory", "8GB", "power_connector", "8-pin + 6-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 2070", "NVIDIA", "GeForce RTX 2070", "seed-gpu-rtx2070", 57001, pazaruvaj, map("tdp_watts", "175", "recommended_psu_watts", "550", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 2060 Super", "NVIDIA", "GeForce RTX 2060 Super", "seed-gpu-rtx2060super", 52051, plasico, map("tdp_watts", "175", "recommended_psu_watts", "550", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 2060", "NVIDIA", "GeForce RTX 2060", "seed-gpu-rtx2060", 52051, jar, map("tdp_watts", "160", "recommended_psu_watts", "500", "memory", "6GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3090 Ti", "NVIDIA", "GeForce RTX 3090 Ti", "seed-gpu-rtx3090ti", 120000, pazaruvaj, map("tdp_watts", "450", "recommended_psu_watts", "850", "memory", "24GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3090", "NVIDIA", "GeForce RTX 3090", "seed-gpu-rtx3090", 95000, plasico, map("tdp_watts", "350", "recommended_psu_watts", "750", "memory", "24GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3080 Ti", "NVIDIA", "GeForce RTX 3080 Ti", "seed-gpu-rtx3080ti", 78356, jar, map("tdp_watts", "350", "recommended_psu_watts", "750", "memory", "12GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3080", "NVIDIA", "GeForce RTX 3080", "seed-gpu-rtx3080", 120683, pazaruvaj, map("tdp_watts", "320", "recommended_psu_watts", "750", "memory", "10GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3070 Ti", "NVIDIA", "GeForce RTX 3070 Ti", "seed-gpu-rtx3070ti", 195387, plasico, map("tdp_watts", "290", "recommended_psu_watts", "750", "memory", "8GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3070", "NVIDIA", "GeForce RTX 3070", "seed-gpu-rtx3070", 81621, jar, map("tdp_watts", "220", "recommended_psu_watts", "650", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3060 Ti", "NVIDIA", "GeForce RTX 3060 Ti", "seed-gpu-rtx3060ti", 73625, pazaruvaj, map("tdp_watts", "200", "recommended_psu_watts", "600", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3060", "NVIDIA", "GeForce RTX 3060", "seed-gpu-rtx3060", 17601, plasico, map("tdp_watts", "170", "recommended_psu_watts", "550", "memory", "12GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 3050", "NVIDIA", "GeForce RTX 3050", "seed-gpu-rtx3050", 44002, jar, map("tdp_watts", "130", "recommended_psu_watts", "450", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 4090", "NVIDIA", "GeForce RTX 4090", "seed-gpu-rtx4090", 336933, pazaruvaj, map("tdp_watts", "450", "recommended_psu_watts", "850", "memory", "24GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 4080 Super", "NVIDIA", "GeForce RTX 4080 Super", "seed-gpu-rtx4080super", 272993, plasico, map("tdp_watts", "320", "recommended_psu_watts", "750", "memory", "16GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 4080", "NVIDIA", "GeForce RTX 4080", "seed-gpu-rtx4080", 272993, jar, map("tdp_watts", "320", "recommended_psu_watts", "750", "memory", "16GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 4070 Ti", "NVIDIA", "GeForce RTX 4070 Ti", "seed-gpu-rtx4070ti", 195387, pazaruvaj, map("tdp_watts", "285", "recommended_psu_watts", "700", "memory", "12GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 4070", "NVIDIA", "GeForce RTX 4070", "seed-gpu-rtx4070", 273229, plasico, map("tdp_watts", "200", "recommended_psu_watts", "650", "memory", "12GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 5090", "NVIDIA", "GeForce RTX 5090", "seed-gpu-rtx5090", 420000, jar, map("tdp_watts", "600", "recommended_psu_watts", "1000", "memory", "32GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 5070 Ti", "NVIDIA", "GeForce RTX 5070 Ti", "seed-gpu-rtx5070ti", 205167, pazaruvaj, map("tdp_watts", "300", "recommended_psu_watts", "750", "memory", "16GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "NVIDIA GeForce RTX 5060", "NVIDIA", "GeForce RTX 5060", "seed-gpu-rtx5060", 68167, plasico, map("tdp_watts", "170", "recommended_psu_watts", "550", "memory", "12GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "AMD Radeon RX 5700 XT", "AMD", "Radeon RX 5700 XT", "seed-gpu-rx5700xt", 122056, jar, map("tdp_watts", "225", "recommended_psu_watts", "600", "memory", "8GB", "power_connector", "8-pin + 6-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 5700", "AMD", "Radeon RX 5700", "seed-gpu-rx5700", 119098, pazaruvaj, map("tdp_watts", "180", "recommended_psu_watts", "600", "memory", "8GB", "power_connector", "8-pin + 6-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 5600 XT", "AMD", "Radeon RX 5600 XT", "seed-gpu-rx5600xt", 295526, plasico, map("tdp_watts", "150", "recommended_psu_watts", "450", "memory", "6GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 5500 XT", "AMD", "Radeon RX 5500 XT", "seed-gpu-rx5500xt", 138668, jar, map("tdp_watts", "130", "recommended_psu_watts", "450", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6950 XT", "AMD", "Radeon RX 6950 XT", "seed-gpu-rx6950xt", 138668, pazaruvaj, map("tdp_watts", "335", "recommended_psu_watts", "850", "memory", "16GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6900 XT", "AMD", "Radeon RX 6900 XT", "seed-gpu-rx6900xt", 246435, plasico, map("tdp_watts", "300", "recommended_psu_watts", "850", "memory", "16GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6800 XT", "AMD", "Radeon RX 6800 XT", "seed-gpu-rx6800xt", 53199, jar, map("tdp_watts", "300", "recommended_psu_watts", "750", "memory", "16GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6800", "AMD", "Radeon RX 6800", "seed-gpu-rx6800", 53199, pazaruvaj, map("tdp_watts", "250", "recommended_psu_watts", "650", "memory", "16GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6750 XT", "AMD", "Radeon RX 6750 XT", "seed-gpu-rx6750xt", 83905, plasico, map("tdp_watts", "250", "recommended_psu_watts", "650", "memory", "12GB", "power_connector", "8-pin + 6-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6700 XT", "AMD", "Radeon RX 6700 XT", "seed-gpu-rx6700xt", 97400, jar, map("tdp_watts", "230", "recommended_psu_watts", "650", "memory", "12GB", "power_connector", "8-pin + 6-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6650 XT", "AMD", "Radeon RX 6650 XT", "seed-gpu-rx6650xt", 136713, pazaruvaj, map("tdp_watts", "180", "recommended_psu_watts", "500", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6600 XT", "AMD", "Radeon RX 6600 XT", "seed-gpu-rx6600xt", 136713, plasico, map("tdp_watts", "160", "recommended_psu_watts", "500", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6600", "AMD", "Radeon RX 6600", "seed-gpu-rx6600", 136900, jar, map("tdp_watts", "132", "recommended_psu_watts", "450", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 6500 XT", "AMD", "Radeon RX 6500 XT", "seed-gpu-rx6500xt", 38921, pazaruvaj, map("tdp_watts", "107", "recommended_psu_watts", "400", "memory", "4GB", "power_connector", "6-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 7900 XTX", "AMD", "Radeon RX 7900 XTX", "seed-gpu-rx7900xtx", 195000, plasico, map("tdp_watts", "355", "recommended_psu_watts", "800", "memory", "24GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 7900 XT", "AMD", "Radeon RX 7900 XT", "seed-gpu-rx7900xt", 155000, jar, map("tdp_watts", "315", "recommended_psu_watts", "750", "memory", "20GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 7900 GRE", "AMD", "Radeon RX 7900 GRE", "seed-gpu-rx7900gre", 115000, pazaruvaj, map("tdp_watts", "260", "recommended_psu_watts", "700", "memory", "16GB", "power_connector", "2x 8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 7600", "AMD", "Radeon RX 7600", "seed-gpu-rx7600", 62391, plasico, map("tdp_watts", "165", "recommended_psu_watts", "550", "memory", "8GB", "power_connector", "8-pin")),
                part(PartCategory.GPU, "AMD Radeon RX 9070", "AMD", "Radeon RX 9070", "seed-gpu-rx9070", 138668, jar, map("tdp_watts", "250", "recommended_psu_watts", "650", "memory", "12GB", "power_connector", "12VHPWR")),
                part(PartCategory.GPU, "AMD Radeon RX 9060 XT", "AMD", "Radeon RX 9060 XT", "seed-gpu-rx9060xt", 87817, pazaruvaj, map("tdp_watts", "180", "recommended_psu_watts", "600", "memory", "12GB", "power_connector", "8-pin")),

                part(PartCategory.STORAGE, "Kingston NV2 500GB NVMe", "Kingston", "NV2 500GB", "seed-ssd-nv2-500", 6900, jar, map("interface", "M.2 NVMe", "capacity", "500GB")),
                part(PartCategory.STORAGE, "WD Blue SN580 1TB NVMe", "Western Digital", "Blue SN580 1TB", "seed-ssd-sn580-1tb", 12900, plasico, map("interface", "M.2 NVMe", "capacity", "1TB")),
                part(PartCategory.STORAGE, "Samsung 990 EVO Plus 1TB NVMe", "Samsung", "990 EVO Plus 1TB", "seed-ssd-990-evo-1tb", 16999, pazaruvaj, map("interface", "M.2 NVMe", "capacity", "1TB")),
                part(PartCategory.STORAGE, "Crucial P3 Plus 1TB NVMe", "Crucial", "P3 Plus 1TB", "seed-ssd-p3plus-1tb", 14500, jar, map("interface", "M.2 NVMe", "capacity", "1TB")),
                part(PartCategory.STORAGE, "Crucial P3 Plus 2TB NVMe", "Crucial", "P3 Plus 2TB", "seed-ssd-p3plus-2tb", 23900, plasico, map("interface", "M.2 NVMe", "capacity", "2TB")),
                part(PartCategory.STORAGE, "Samsung 990 PRO 2TB NVMe", "Samsung", "990 PRO 2TB", "seed-ssd-990-pro-2tb", 34900, pazaruvaj, map("interface", "M.2 NVMe", "capacity", "2TB")),
                part(PartCategory.STORAGE, "WD Black SN850X 2TB NVMe", "Western Digital", "Black SN850X 2TB", "seed-ssd-sn850x-2tb", 32900, jar, map("interface", "M.2 NVMe", "capacity", "2TB")),
                part(PartCategory.STORAGE, "Kingston KC3000 2TB NVMe", "Kingston", "KC3000 2TB", "seed-ssd-kc3000-2tb", 29900, plasico, map("interface", "M.2 NVMe", "capacity", "2TB")),
                part(PartCategory.STORAGE, "Seagate Barracuda 4TB HDD", "Seagate", "Barracuda 4TB", "seed-hdd-barracuda-4tb", 18900, pazaruvaj, map("interface", "SATA", "capacity", "4TB")),
                part(PartCategory.STORAGE, "Samsung 870 EVO 2TB SATA SSD", "Samsung", "870 EVO 2TB", "seed-ssd-870-evo-2tb", 29900, jar, map("interface", "SATA", "capacity", "2TB")),

                part(PartCategory.PSU, "be quiet! Pure Power 12 M 550W", "be quiet!", "Pure Power 12 M 550W", "seed-psu-550", 18900, jar, map("wattage", "550", "efficiency", "80+ Gold")),
                part(PartCategory.PSU, "Corsair CX650 650W Bronze", "Corsair", "CX650 650W Bronze", "seed-psu-cx650", 14900, pazaruvaj, map("wattage", "650", "efficiency", "80+ Bronze")),
                part(PartCategory.PSU, "Seasonic B12 BC 650W Bronze", "Seasonic", "B12 BC 650W Bronze", "seed-psu-b12-650", 15900, plasico, map("wattage", "650", "efficiency", "80+ Bronze")),
                part(PartCategory.PSU, "Cooler Master MWE Gold 650 V2", "Cooler Master", "MWE Gold 650 V2", "seed-psu-mwe-650", 19900, jar, map("wattage", "650", "efficiency", "80+ Gold")),
                part(PartCategory.PSU, "Seasonic Focus GX-750 Gold", "Seasonic", "Focus GX-750 Gold", "seed-psu-gx750", 27900, pazaruvaj, map("wattage", "750", "efficiency", "80+ Gold")),
                part(PartCategory.PSU, "Corsair RM750e ATX 3.0", "Corsair", "RM750e ATX 3.0", "seed-psu-rm750e", 24900, plasico, map("wattage", "750", "efficiency", "80+ Gold")),
                part(PartCategory.PSU, "be quiet! Pure Power 12 M 850W", "be quiet!", "Pure Power 12 M 850W", "seed-psu-purepower-850", 28900, jar, map("wattage", "850", "efficiency", "80+ Gold")),
                part(PartCategory.PSU, "Corsair RM850x Shift 850W", "Corsair", "RM850x Shift 850W", "seed-psu-rm850x-shift", 34900, pazaruvaj, map("wattage", "850", "efficiency", "80+ Gold")),
                part(PartCategory.PSU, "Seasonic Vertex GX-1000 Gold", "Seasonic", "Vertex GX-1000 Gold", "seed-psu-vertex-1000", 44900, plasico, map("wattage", "1000", "efficiency", "80+ Gold")),
                part(PartCategory.PSU, "ASUS ROG Loki 1000W Platinum", "ASUS", "ROG Loki 1000W Platinum", "seed-psu-loki-1000", 57900, jar, map("wattage", "1000", "efficiency", "80+ Platinum")),

                part(PartCategory.CASE, "DeepCool CC560 V2", "DeepCool", "CC560 V2", "seed-case-cc560-v2", 9900, jar, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Zalman S2 TG", "Zalman", "S2 TG", "seed-case-zalman-s2", 8900, pazaruvaj, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Fractal Design Pop Air Black", "Fractal", "Pop Air Black", "seed-case-pop-air", 18900, plasico, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "NZXT H5 Flow 2024", "NZXT", "H5 Flow 2024", "seed-case-h5-flow", 20900, jar, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Corsair 4000D Airflow", "Corsair", "4000D Airflow", "seed-case-4000d", 21900, pazaruvaj, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Lian Li Lancool 216", "Lian Li", "Lancool 216", "seed-case-lancool-216", 24900, plasico, map("motherboard_support", "E-ATX, ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Fractal Design North Charcoal", "Fractal", "North Charcoal", "seed-case-north", 31900, jar, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Phanteks XT Pro Ultra", "Phanteks", "XT Pro Ultra", "seed-case-xt-pro-ultra", 16900, pazaruvaj, map("motherboard_support", "E-ATX, ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Cooler Master MasterBox TD500 Mesh V2", "Cooler Master", "MasterBox TD500 Mesh V2", "seed-case-td500-v2", 19900, plasico, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "be quiet! Pure Base 500DX", "be quiet!", "Pure Base 500DX", "seed-case-500dx", 25900, jar, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),

                part(PartCategory.COOLER, "DeepCool AK400 Digital", "DeepCool", "AK400 Digital", "seed-cooler-ak400", 8900, pazaruvaj, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "Arctic Freezer 36", "Arctic", "Freezer 36", "seed-cooler-freezer-36", 6900, jar, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "Cooler Master Hyper 212 Black", "Cooler Master", "Hyper 212 Black", "seed-cooler-hyper-212", 7900, plasico, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "DeepCool AK620 Digital", "DeepCool", "AK620 Digital", "seed-cooler-ak620", 14900, pazaruvaj, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "be quiet! Dark Rock Pro 5", "be quiet!", "Dark Rock Pro 5", "seed-cooler-dark-rock-pro-5", 19900, jar, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "Noctua NH-D15 chromax.black", "Noctua", "NH-D15 chromax.black", "seed-cooler-nh-d15", 24900, plasico, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "Arctic Liquid Freezer III 240", "Arctic", "Liquid Freezer III 240", "seed-cooler-lf3-240", 16900, pazaruvaj, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "Arctic Liquid Freezer III 360", "Arctic", "Liquid Freezer III 360", "seed-cooler-lf3-360", 21900, jar, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "Corsair iCUE H100i Elite RGB", "Corsair", "iCUE H100i Elite RGB", "seed-cooler-h100i", 26900, plasico, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),
                part(PartCategory.COOLER, "NZXT Kraken 360 RGB", "NZXT", "Kraken 360 RGB", "seed-cooler-kraken-360", 39900, pazaruvaj, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200")),

                part(PartCategory.MONITOR, "AOC 24G4X 24 inch", "AOC", "24G4X", "seed-monitor-24g4x", 29900, jar, map("resolution", "1920x1080", "refresh_rate", "180Hz")),
                part(PartCategory.MONITOR, "LG UltraGear 24GN60R-B 24 inch", "LG", "UltraGear 24GN60R-B", "seed-monitor-24gn60r", 32900, plasico, map("resolution", "1920x1080", "refresh_rate", "144Hz")),
                part(PartCategory.MONITOR, "AOC Q27G4X 27 inch", "AOC", "Q27G4X", "seed-monitor-q27g4x", 46900, pazaruvaj, map("resolution", "2560x1440", "refresh_rate", "180Hz")),
                part(PartCategory.MONITOR, "LG UltraGear 27GP850-B 27 inch", "LG", "UltraGear 27GP850-B", "seed-monitor-27gp850", 51900, jar, map("resolution", "2560x1440", "refresh_rate", "165Hz")),
                part(PartCategory.MONITOR, "Dell G2724D 27 inch", "Dell", "G2724D", "seed-monitor-g2724d", 54900, plasico, map("resolution", "2560x1440", "refresh_rate", "165Hz")),
                part(PartCategory.MONITOR, "Gigabyte M27Q 27 inch", "Gigabyte", "M27Q", "seed-monitor-m27q", 59900, pazaruvaj, map("resolution", "2560x1440", "refresh_rate", "170Hz")),
                part(PartCategory.MONITOR, "Samsung Odyssey G5 32 inch", "Samsung", "Odyssey G5 32 inch", "seed-monitor-g5-32", 58900, jar, map("resolution", "2560x1440", "refresh_rate", "165Hz")),
                part(PartCategory.MONITOR, "LG UltraGear 27GR93U-B 27 inch", "LG", "UltraGear 27GR93U-B", "seed-monitor-27gr93u", 89900, plasico, map("resolution", "3840x2160", "refresh_rate", "144Hz")),
                part(PartCategory.MONITOR, "Dell Alienware AW3423DWF 34 inch", "Dell", "Alienware AW3423DWF", "seed-monitor-aw3423dwf", 159900, pazaruvaj, map("resolution", "3440x1440", "refresh_rate", "165Hz")),
                part(PartCategory.MONITOR, "Samsung Odyssey OLED G8 34 inch", "Samsung", "Odyssey OLED G8", "seed-monitor-oled-g8", 179900, jar, map("resolution", "3440x1440", "refresh_rate", "175Hz")),
                part(PartCategory.MOTHERBOARD, "MSI B450 TOMAHAWK MAX II", "MSI", "B450 TOMAHAWK MAX II", "seed-mb-b450-tomahawk-max", 35009, jar, map("socket", "AM4", "memory_type", "DDR4", "form_factor", "ATX", "max_memory_speed_mhz", "4133", "max_memory_gb", "128")),
                part(PartCategory.MOTHERBOARD, "Gigabyte B550 AORUS ELITE V2", "Gigabyte", "B550 AORUS ELITE V2", "seed-mb-b550-aorus-elite", 33863, pazaruvaj, map("socket", "AM4", "memory_type", "DDR4", "form_factor", "ATX", "max_memory_speed_mhz", "4733", "max_memory_gb", "128")),
                part(PartCategory.MOTHERBOARD, "ASUS ROG STRIX B550-F GAMING", "ASUS", "ROG STRIX B550-F GAMING", "seed-mb-b550-f-gaming", 27243, plasico, map("socket", "AM4", "memory_type", "DDR4", "form_factor", "ATX", "max_memory_speed_mhz", "4600", "max_memory_gb", "128")),
                part(PartCategory.MOTHERBOARD, "ASRock B450M-HDV R4.0", "ASRock", "B450M-HDV R4.0", "seed-mb-b450m-hdv", 14666, jar, map("socket", "AM4", "memory_type", "DDR4", "form_factor", "Micro-ATX", "max_memory_speed_mhz", "3200", "max_memory_gb", "64")),
                part(PartCategory.MOTHERBOARD, "ASUS ROG STRIX X670E-E GAMING WIFI", "ASUS", "ROG STRIX X670E-E GAMING WIFI", "seed-mb-x670e-e-gaming", 87817, pazaruvaj, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "8000", "max_memory_gb", "192", "m2_slots", "4")),
                part(PartCategory.MOTHERBOARD, "Gigabyte B650M AORUS ELITE AX", "Gigabyte", "B650M AORUS ELITE AX", "seed-mb-b650m-aorus-elite", 34560, plasico, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "Micro-ATX", "max_memory_speed_mhz", "8000", "max_memory_gb", "192", "m2_slots", "2")),
                part(PartCategory.MOTHERBOARD, "MSI PRO B650-S WIFI", "MSI", "PRO B650-S WIFI", "seed-mb-b650-s-wifi", 44524, jar, map("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "7200", "max_memory_gb", "192", "m2_slots", "2")),
                part(PartCategory.MOTHERBOARD, "ASUS Prime H610M-K D4", "ASUS", "Prime H610M-K D4", "seed-mb-h610m-k-d4", 13904, pazaruvaj, map("socket", "LGA1700", "memory_type", "DDR4", "form_factor", "Micro-ATX", "max_memory_speed_mhz", "3200", "max_memory_gb", "64", "m2_slots", "1")),
                part(PartCategory.MOTHERBOARD, "MSI MAG B760 TOMAHAWK WIFI", "MSI", "MAG B760 TOMAHAWK WIFI", "seed-mb-b760-tomahawk", 30314, plasico, map("socket", "LGA1700", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "7000", "max_memory_gb", "192", "m2_slots", "3")),
                part(PartCategory.MOTHERBOARD, "Gigabyte B760M DS3H DDR4", "Gigabyte", "B760M DS3H DDR4", "seed-mb-b760m-ds3h-d4", 16697, jar, map("socket", "LGA1700", "memory_type", "DDR4", "form_factor", "Micro-ATX", "max_memory_speed_mhz", "5333", "max_memory_gb", "128", "m2_slots", "2")),
                part(PartCategory.MOTHERBOARD, "MSI Z890 GAMING PLUS WIFI", "MSI", "Z890 GAMING PLUS WIFI", "seed-mb-z890-gaming-plus", 45962, pazaruvaj, map("socket", "LGA1851", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "9200", "max_memory_gb", "256", "m2_slots", "4")),
                part(PartCategory.MOTHERBOARD, "ASUS ROG MAXIMUS Z890 HERO", "ASUS", "ROG MAXIMUS Z890 HERO", "seed-mb-z890-hero", 110000, plasico, map("socket", "LGA1851", "memory_type", "DDR5", "form_factor", "ATX", "max_memory_speed_mhz", "9200", "max_memory_gb", "256", "m2_slots", "6")),
                part(PartCategory.RAM, "Corsair Vengeance LPX 16GB DDR4-3200", "Corsair", "Vengeance LPX 16GB DDR4-3200", "seed-ram-lpx-16-3200", 29927, jar, map("memory_type", "DDR4", "capacity", "16GB", "speed_mhz", "3200")),
                part(PartCategory.RAM, "G.Skill Aegis 16GB DDR4-3200", "G.Skill", "Aegis 16GB DDR4-3200", "seed-ram-aegis-16-3200", 21653, pazaruvaj, map("memory_type", "DDR4", "capacity", "16GB", "speed_mhz", "3200")),
                part(PartCategory.RAM, "Kingston Fury Beast RGB 32GB DDR4-3200", "Kingston", "Fury Beast RGB 32GB DDR4-3200", "seed-ram-fury-rgb-32-3200", 55260, plasico, map("memory_type", "DDR4", "capacity", "32GB", "speed_mhz", "3200")),
                part(PartCategory.RAM, "Team Group T-Force Vulcan Z 16GB DDR4-3600", "TeamGroup", "T-Force Vulcan Z 16GB DDR4-3600", "seed-ram-vulcan-16-3600", 28164, jar, map("memory_type", "DDR4", "capacity", "16GB", "speed_mhz", "3600")),
                part(PartCategory.RAM, "G.Skill Flare X5 32GB DDR5-6000", "G.Skill", "Flare X5 32GB DDR5-6000", "seed-ram-flare-32-6000", 22000, pazaruvaj, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "6000")),
                part(PartCategory.RAM, "Corsair Vengeance 32GB DDR5-5200", "Corsair", "Vengeance 32GB DDR5-5200", "seed-ram-corsair-32-5200", 99505, plasico, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "5200")),
                part(PartCategory.RAM, "Lexar Thor OC 32GB DDR5-6000", "Lexar", "Thor OC 32GB DDR5-6000", "seed-ram-thor-32-6000", 93285, jar, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "6000")),
                part(PartCategory.RAM, "Patriot Viper Venom 32GB DDR5-6400", "Patriot", "Viper Venom 32GB DDR5-6400", "seed-ram-viper-32-6400", 92939, pazaruvaj, map("memory_type", "DDR5", "capacity", "32GB", "speed_mhz", "6400")),
                part(PartCategory.RAM, "Kingston Fury Renegade RGB 48GB DDR5-6400", "Kingston", "Fury Renegade RGB 48GB DDR5-6400", "seed-ram-renegade-48-6400", 32000, plasico, map("memory_type", "DDR5", "capacity", "48GB", "speed_mhz", "6400")),
                part(PartCategory.STORAGE, "Samsung 980 Pro 1TB NVMe", "Samsung", "980 Pro 1TB", "seed-ssd-980-pro-1tb", 42813, jar, map("interface", "M.2 NVMe", "capacity", "1TB")),
                part(PartCategory.STORAGE, "Crucial P3 1TB NVMe", "Crucial", "P3 1TB", "seed-ssd-p3-1tb", 50646, pazaruvaj, map("interface", "M.2 NVMe", "capacity", "1TB")),
                part(PartCategory.STORAGE, "Lexar NM790 2TB NVMe", "Lexar", "NM790 2TB", "seed-ssd-nm790-2tb", 50687, plasico, map("interface", "M.2 NVMe", "capacity", "2TB")),
                part(PartCategory.STORAGE, "WD Black SN770 1TB NVMe", "Western Digital", "Black SN770 1TB", "seed-ssd-sn770-1tb", 36167, jar, map("interface", "M.2 NVMe", "capacity", "1TB")),
                part(PartCategory.STORAGE, "Kingston NV2 2TB NVMe", "Kingston", "NV2 2TB", "seed-ssd-nv2-2tb", 44789, pazaruvaj, map("interface", "M.2 NVMe", "capacity", "2TB")),
                part(PartCategory.STORAGE, "Samsung 990 Pro 4TB NVMe", "Samsung", "990 Pro 4TB", "seed-ssd-990-pro-4tb", 113243, plasico, map("interface", "M.2 NVMe", "capacity", "4TB")),
                part(PartCategory.STORAGE, "Crucial MX500 1TB SATA SSD", "Crucial", "MX500 1TB", "seed-ssd-mx500-1tb", 18796, jar, map("interface", "SATA", "capacity", "1TB")),
                part(PartCategory.STORAGE, "Kingston A400 480GB SATA SSD", "Kingston", "A400 480GB", "seed-ssd-a400-480gb", 17035, pazaruvaj, map("interface", "SATA", "capacity", "480GB")),
                part(PartCategory.STORAGE, "WD Blue 2TB HDD", "Western Digital", "Blue 2TB HDD", "seed-hdd-blue-2tb", 29142, plasico, map("interface", "SATA", "capacity", "2TB")),
                part(PartCategory.STORAGE, "Seagate IronWolf 8TB NAS HDD", "Seagate", "IronWolf 8TB", "seed-hdd-ironwolf-8tb", 62383, jar, map("interface", "SATA", "capacity", "8TB")),
                part(PartCategory.PSU, "Corsair RM850x 850W Gold", "Corsair", "RM850x Gold", "seed-psu-rm850x-gold", 27380, pazaruvaj, map("wattage", "850", "efficiency", "80+ Gold", "connectors", "12VHPWR")),
                part(PartCategory.PSU, "MSI MAG A850GL 850W Gold", "MSI", "MAG A850GL Gold", "seed-psu-a850gl", 19363, plasico, map("wattage", "850", "efficiency", "80+ Gold", "connectors", "12VHPWR")),
                part(PartCategory.PSU, "be quiet! System Power 10 750W", "be quiet!", "System Power 10 750W", "seed-psu-sp10-750", 15077, jar, map("wattage", "750", "efficiency", "80+ Bronze", "connectors", "None")),
                part(PartCategory.PSU, "Seasonic Focus GX-850 850W Gold", "Seasonic", "Focus GX-850 Gold", "seed-psu-gx850-gold", 25230, pazaruvaj, map("wattage", "850", "efficiency", "80+ Gold", "connectors", "12VHPWR")),
                part(PartCategory.PSU, "Corsair RM1000x Shift 1000W Gold", "Corsair", "RM1000x Shift Gold", "seed-psu-rm1000x-shift", 33054, plasico, map("wattage", "1000", "efficiency", "80+ Gold", "connectors", "12VHPWR")),
                part(PartCategory.PSU, "MSI MAG A650BN 650W Bronze", "MSI", "MAG A650BN Bronze", "seed-psu-a650bn", 8486, jar, map("wattage", "650", "efficiency", "80+ Bronze", "connectors", "None")),
                part(PartCategory.PSU, "EVGA SuperNOVA 750 GT Gold", "EVGA", "SuperNOVA 750 GT", "seed-psu-evga-750gt", 23274, pazaruvaj, map("wattage", "750", "efficiency", "80+ Gold", "connectors", "None")),
                part(PartCategory.PSU, "FSP Group Hydro G Pro 1000W Gold", "FSP Group", "Hydro G Pro 1000W", "seed-psu-hydro-g-1000", 32498, plasico, map("wattage", "1000", "efficiency", "80+ Gold", "connectors", "12VHPWR")),
                part(PartCategory.CASE, "Lian Li O11 Dynamic EVO", "Lian Li", "O11 Dynamic EVO", "seed-case-o11d-evo", 44789, jar, map("motherboard_support", "E-ATX, ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "NZXT H9 Flow", "NZXT", "H9 Flow", "seed-case-h9-flow", 37157, pazaruvaj, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Corsair 3000D Airflow", "Corsair", "3000D Airflow", "seed-case-3000d", 22488, plasico, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Fractal Design Terra", "Fractal", "Terra", "seed-case-terra", 36181, jar, map("motherboard_support", "Mini-ITX")),
                part(PartCategory.CASE, "Fractal Design Meshify 2 Compact", "Fractal", "Meshify 2 Compact", "seed-case-meshify-2-compact", 31098, pazaruvaj, map("motherboard_support", "ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "ASUS Prime AP201", "ASUS", "Prime AP201", "seed-case-ap201", 13904, plasico, map("motherboard_support", "Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "Montech AIR 903 MAX", "Montech", "AIR 903 MAX", "seed-case-air903-max", 38989, jar, map("motherboard_support", "E-ATX, ATX, Micro-ATX, Mini-ITX")),
                part(PartCategory.CASE, "DeepCool CH370", "DeepCool", "CH370", "seed-case-ch370", 9988, pazaruvaj, map("motherboard_support", "Micro-ATX, Mini-ITX")),
                part(PartCategory.COOLER, "Thermalright Peerless Assassin 120 SE", "Thermalright", "Peerless Assassin 120 SE", "seed-cooler-pa120-se", 6769, plasico, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200, LGA1151")),
                part(PartCategory.COOLER, "Noctua NH-U12S Redux", "Noctua", "NH-U12S Redux", "seed-cooler-u12s-redux", 10608, jar, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200, LGA1151")),
                part(PartCategory.COOLER, "Arctic Liquid Freezer III 280", "Arctic", "Liquid Freezer III 280", "seed-cooler-lf3-280", 13965, pazaruvaj, map("supported_sockets", "AM5, AM4, LGA1700, LGA1851")),
                part(PartCategory.COOLER, "Arctic Liquid Freezer III 420", "Arctic", "Liquid Freezer III 420", "seed-cooler-lf3-420", 18598, plasico, map("supported_sockets", "AM5, AM4, LGA1700, LGA1851")),
                part(PartCategory.COOLER, "NZXT Kraken Elite 360 RGB", "NZXT", "Kraken Elite 360", "seed-cooler-kraken-elite-360", 64834, jar, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200, LGA1151, LGA1851")),
                part(PartCategory.COOLER, "Thermalright Assassin X 120 Refined SE", "Thermalright", "Assassin X 120 Refined SE", "seed-cooler-ax120-se", 5300, pazaruvaj, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200, LGA1151")),
                part(PartCategory.COOLER, "be quiet! Pure Loop 2 240", "be quiet!", "Pure Loop 2 240", "seed-cooler-pure-loop-240", 21420, plasico, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200, LGA1151")),
                part(PartCategory.COOLER, "DeepCool LT720 360mm", "DeepCool", "LT720 360mm", "seed-cooler-lt720-360", 27186, jar, map("supported_sockets", "AM5, AM4, LGA1700, LGA1200, LGA1151"))
        ));
    }

    private void seedAll(List<SeedPart> parts) {
        parts.forEach(part -> seed(product(
                part.category(),
                part.name(),
                part.manufacturer(),
                part.model(),
                part.sourceId(),
                part.priceBgnMinor(),
                part.specs(),
                part.merchant()
        )));
    }

    private SeedPart part(
            PartCategory category,
            String name,
            String manufacturer,
            String model,
            String sourceId,
            long priceBgnMinor,
            Merchant merchant,
            Map<String, String> specs
    ) {
        return new SeedPart(category, name, manufacturer, model, sourceId, priceBgnMinor, merchant, specs);
    }

    private Product product(
            PartCategory category,
            String name,
            String manufacturer,
            String model,
            String sourceId,
            long priceBgnMinor,
            Map<String, String> specs,
            Merchant merchant
    ) {
        Product product = new Product(category, name, SourceType.SEED, sourceId);
        String imageUrl = SEED_IMAGES.getOrDefault(sourceId, category.placeholderImage());
        product.updateCatalogData(
                name,
                manufacturer,
                model,
                merchant.getWebsiteUrl(),
                imageUrl,
                BigDecimal.valueOf(4.7),
                3,
                OffsetDateTime.now()
        );
        product.replaceSpecs(specs);
        product.replaceOffers(List.of(new Offer(merchant, name, priceBgnMinor, bgnToEur(priceBgnMinor), "наличен", "цена от български магазин", merchant.getWebsiteUrl())));
        return product;
    }

    private void seed(Product product) {
        Optional<Product> existingOpt = productRepository.findBySourceAndSourceProductId(product.getSource(), product.getSourceProductId());
        if (existingOpt.isPresent()) {
            Product existing = existingOpt.get();
            existing.replaceSpecs(product.specMap());
            existing.replaceOffers(product.getOffers());
            existing.updateCatalogData(
                    product.getName(),
                    product.getManufacturer(),
                    product.getModel(),
                    product.getSourceUrl(),
                    product.getImageUrl(),
                    product.getRating(),
                    product.getShopCount(),
                    product.getLastImportedAt()
            );
            productRepository.save(existing);
            return;
        }
        Product saved = productRepository.save(product);
        priceSnapshotRepository.save(new PriceSnapshot(saved, SourceType.SEED, saved.getLowestPriceBgnMinor(), saved.getLowestPriceEurMinor()));
    }

    private Merchant merchant(SourceType source, String name, String websiteUrl) {
        return merchantRepository.findBySourceAndName(source, name)
                .orElseGet(() -> merchantRepository.save(new Merchant(source, name, websiteUrl)));
    }

    private long bgnToEur(long bgnMinor) {
        return Math.round(bgnMinor / 1.95583);
    }

    private Map<String, String> map(String... values) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int index = 0; index < values.length; index += 2) {
            map.put(values[index], values[index + 1]);
        }
        return map;
    }

    private record SeedPart(
            PartCategory category,
            String name,
            String manufacturer,
            String model,
            String sourceId,
            long priceBgnMinor,
            Merchant merchant,
            Map<String, String> specs
    ) {
    }
}
