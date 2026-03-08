package org.example.goalinproject.system_governance;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.goalinproject.entity.SystemConfig;
import org.example.goalinproject.system_governance.repository.SASystemConfigRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SystemInitializer implements CommandLineRunner {
    private final SASystemConfigRepository configRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (configRepository.findByKey("SYSTEM_RECOVERY_KEY").isEmpty()) {
            String rawKey = UUID.randomUUID().toString().replace("-", "").toUpperCase();

            SystemConfig config = new SystemConfig();
            config.setKey("SYSTEM_RECOVERY_KEY");
            config.setValue(passwordEncoder.encode(rawKey)); // Hash mã
            config.setGroupName("SECURITY");
            config.setDescription("Master Recovery Key for Super Admin emergency access");
            configRepository.save(config);

            System.out.println("=================================================");
            System.out.println("🚨 MASTER RECOVERY KEY GENERATED (SAVE IT NOW!) 🚨");
            System.out.println("KEY: " + rawKey);
            System.out.println("=================================================");
        }
    }
}