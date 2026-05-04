package com.springrest.crecomonline.controllers;

import java.util.ArrayList;
import java.util.HashMap;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import com.springrest.crecomonline.params.Params;

@RestController
@RequestMapping("/users")
@CrossOrigin("*")
public class UsersController {
	
	@Autowired
	private MongoTemplate mongoTemplate;
	
	@GetMapping("/getSubmissions")
	public HashMap<String, Object> getSubmissions(@RequestParam("email") String email) {

		HashMap<String, Object> statusResult = new HashMap<>();

		FindIterable<Document> iterable = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME)
				.find(new Document("email", email));

		Document doc = iterable.first();

		if (doc != null) {

			statusResult.put("success", true);
			statusResult.put("result", doc.get("submissions"));

		} else {

			statusResult.put("success", false);
			statusResult.put("err", "No User found with this email");

		}

		return statusResult;

	}

}
