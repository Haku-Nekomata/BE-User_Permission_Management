package local.example.user_permission_management;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import local.example.user_permission_management.config.DataInitializer;
import local.example.user_permission_management.config.DataManager;

@SpringBootApplication
public class UserPermissionManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserPermissionManagementApplication.class, args);
	}

	@Bean
	CommandLineRunner init(DataManager dataManager, DataInitializer dataInitializer) {
		return agrs -> {
			dataManager.createTable();
			dataInitializer.initData();
		};
	}
}
