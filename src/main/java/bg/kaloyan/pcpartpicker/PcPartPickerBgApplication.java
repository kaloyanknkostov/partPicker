package bg.kaloyan.pcpartpicker;

import bg.kaloyan.pcpartpicker.config.AdminProperties;
import bg.kaloyan.pcpartpicker.importing.PazaruvajSourceProperties;
import bg.kaloyan.pcpartpicker.seed.SeedProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({
        AdminProperties.class,
        PazaruvajSourceProperties.class,
        SeedProperties.class
})
public class PcPartPickerBgApplication {

    public static void main(String[] args) {
        SpringApplication.run(PcPartPickerBgApplication.class, args);
    }
}
