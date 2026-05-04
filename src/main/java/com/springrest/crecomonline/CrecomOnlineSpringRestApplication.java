package com.springrest.crecomonline;

import static com.springrest.crecomonline.services.Services.gs;

//(scanBasePackages = "com.springrest.crecomonline")

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.core.MongoTemplate;

@SpringBootApplication
public class CrecomOnlineSpringRestApplication implements CommandLineRunner{
	
	@Autowired
	private MongoTemplate mongoTemplate;

	public static void main(String[] args) {
		SpringApplication.run(CrecomOnlineSpringRestApplication.class, args);
	}


	@Override
	public void run(String... args) throws Exception {

		gs.log("DB Collections ---- " + mongoTemplate.getCollectionNames());
		
	}
}
