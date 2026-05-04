package com.springrest.crecomonline.controllers;

import java.util.HashMap;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.springrest.crecomonline.services.Services.gs;
import com.mongodb.client.FindIterable;
import com.springrest.crecomonline.params.Params;

@RestController
@RequestMapping("/admin")
@CrossOrigin("*")
public class AdminControls {
	
	@Autowired
	private MongoTemplate mongoTemplate;
	
	@GetMapping("/authenticate")
	private HashMap<String, Object> authenticate(@RequestParam("username") String username,
			@RequestParam("password") String password) {
		
		HashMap<String, Object> statusResult = new HashMap<>();
		
		FindIterable<Document> iterable = mongoTemplate.getCollection(Params.ADMINS_COLLECTION_NAME)
				.find(new Document("username", username));

		Document doc = iterable.first();
		
		try {
			
			if(!doc.isEmpty()) {
				
				if(password.equals(gs.decryptString(doc.getString("password"), Params.SECRET_KEY_SPEC))) {
					
					Document resultDoc = doc;

					resultDoc.remove("password");
					resultDoc.remove("_id");
										
					statusResult.put("success", true); 
					statusResult.put("result", resultDoc);
					
					
					
				}else {
					
					statusResult.put("success", false); 
					statusResult.put("err", "Password didn't matched.");
					
				}
				
			}else {
				
				statusResult.put("success", false); 
				statusResult.put("err", "Username not found!");
				
			}
			
		}catch(Exception e) {
			
			statusResult.put("success", false); 
			statusResult.put("err", e.getMessage());
			
		}
		
		
		
		return statusResult;
		
	}

}
