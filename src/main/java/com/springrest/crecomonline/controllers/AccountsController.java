package com.springrest.crecomonline.controllers;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import com.mongodb.client.gridfs.model.GridFSUploadOptions;
import com.mongodb.client.result.InsertOneResult;
import com.springrest.crecomonline.entity.User;
import com.springrest.crecomonline.params.Params;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import static com.springrest.crecomonline.services.Services.gs;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import javax.swing.text.*;
import javax.swing.text.html.*;

// >>>

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Properties;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/accounts")
@CrossOrigin("*")
public class AccountsController {

	@Autowired
	private MongoTemplate mongoTemplate;

	@RequestMapping("/help")
	private String help() {

		return "Known Methods : \n"
				+ "		> authenticate : Authenticate with username and password. Method = GET, Parameters = {username, password}"
				+ "\n" + "		> register : Register a new account, Method = POST";
	}

	@GetMapping("/authenticate")
	private HashMap<String, Object> authenticate(@RequestParam("username") String username,
			@RequestParam("password") String password) {

		HashMap<String, Object> statusResult = new HashMap<>();

		String DocFinderKey = isValidEmail(username) ? "email" : "username";

		try {

			switch (DocFinderKey) {

			case "email":

				if (checkEmailExists(username)) {

					FindIterable<Document> iterable = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME)
							.find(new Document("email", username));

					Document doc = iterable.first();

					if (password.equals(gs.decryptString(doc.getString("password"), Params.SECRET_KEY_SPEC))) {

						Document resultDoc = doc;
						
						resultDoc.remove("submissions");

						resultDoc.remove("password");
						resultDoc.remove("_id");

						statusResult.put("success", true);
						statusResult.put("result", resultDoc);

					} else {
						statusResult.put("success", false);
						statusResult.put("err_code", 201);
						statusResult.put("err", "Password not matched!");
					}

				} else {

					statusResult.put("success", false);
					statusResult.put("err_code", 101);
					statusResult.put("err", "Email not found!");

					return statusResult;
				}

				break;

			case "username":

				if (checkUsernameExists(username)) {

					FindIterable<Document> iterable = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME)
							.find(new Document("username", username));

					Document doc = iterable.first();

					if (password.equals(gs.decryptString(doc.getString("password"), Params.SECRET_KEY_SPEC))) {

						Document resultDoc = doc;

						resultDoc.remove("password");
						resultDoc.remove("_id");

						statusResult.put("success", true);
						statusResult.put("result", resultDoc);

					} else {
						statusResult.put("success", false);
						statusResult.put("err_code", 201);
						statusResult.put("err", "Password not matched!");
					}

				} else {

					statusResult.put("success", false);
					statusResult.put("err_code", 102);
					statusResult.put("err", "Username not found!");

					return statusResult;
				}

				break;

			default:

				statusResult.put("success", false);
				statusResult.put("err_code", 103);
				statusResult.put("err", "Check your username/email");

				return statusResult;

			}

		} catch (Exception e) {

		}

		return statusResult;

	}

	@PostMapping(path = "/register", consumes = "application/json")
	private HashMap<String, Object> register(HttpEntity<String> httpEntity) {

		String userDetails = httpEntity.getBody();

		HashMap<String, Object> statusResult = new HashMap<>();

		try {

			JSONObject jsonObject = new JSONObject(userDetails);

			Set<String> keyset = jsonObject.keySet();
			Iterator<String> keys = keyset.iterator();

			// Checking email exists or not

			if (checkEmailExists(jsonObject.getString("email"))) {

				statusResult.put("status", false);
				statusResult.put("err", "Email already exists!");

				return statusResult;
			}

			MongoCollection<Document> users = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME);

			Document document = new Document();

			while (keys.hasNext()) {

				String key = keys.next();

				if (key.equals("profile_img")) {

					try {

						String base64Data = (String) jsonObject.get(key);

						String base64Image = base64Data.split(",")[1];
						byte[] imageBytes = javax.xml.bind.DatatypeConverter.parseBase64Binary(base64Image);

						BufferedImage img = ImageIO.read(new ByteArrayInputStream(imageBytes));

						ByteArrayOutputStream os = new ByteArrayOutputStream();
						ImageIO.write(img, "jpg", os);
						InputStream is = new ByteArrayInputStream(os.toByteArray());

						GridFSBucket gridFSBucket = GridFSBuckets.create(mongoTemplate.getDb(), "UserProfileImages");
						GridFSUploadOptions options = new GridFSUploadOptions().chunkSizeBytes(1048576)
								.metadata(new Document("type", "image"));

						ObjectId fileId = gridFSBucket.uploadFromStream("img.jpg", is, options);
						System.out.println("The file id of the uploaded image file is: " + fileId.toHexString());

						document.put(key, fileId);

						statusResult.put("imgUploadStatus", true);
						statusResult.put("imgUploadStatusDetails", fileId);

					} catch (Exception e) {
						statusResult.put("imgUploadStatus", false);
						statusResult.put("imgUploadStatusDetails", e.getMessage());
					}

					continue;
				}

				document.put(key, jsonObject.get(key));

			}

			// Generate Username and Password

			String username = generateUsername(jsonObject.getString("name"));
			
			int count = 0;
			
			while(checkUsernameExists(username)) {
				count++;
				username = generateUsername(jsonObject.getString("name"));
				if(count > 100) {
					statusResult.put("status", false);
					statusResult.put("err", "Internal server error occured please try again!");
					
					return statusResult;
				}
			}			
			
			String password = generatePasswordFromDOB(jsonObject.getString("dob"));

			document.put("username", username);
			document.put("password", gs.encryptString(password, Params.SECRET_KEY_SPEC));

			InsertOneResult result = users.insertOne(document);

			if (result.wasAcknowledged()) {
				statusResult.put("status", true);
				statusResult.put("insertedId", result.getInsertedId());

				statusResult.put("username", username);
				statusResult.put("password", password);

			} else {
				statusResult.put("status", false);
			}

		} catch (Exception e) {
			e.printStackTrace();
			statusResult.put("status", false);
			statusResult.put("err", e.getMessage());
		}

//		
//		for(Map.Entry<String, Object> entry : data.entrySet()) {
//			
//			result += entry.getKey() + " " + entry.getValue();
//			
//		}

		return statusResult;

	}

	@GetMapping("/getTotalAccounts")
	private HashMap<String, Object> getTotalAccounts() {
		
		HashMap<String, Object> statusResult = new HashMap<>();
		
		MongoCollection<Document> collection = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME);

		long totalDocuments = collection.countDocuments();
		
		statusResult.put("success", true);
		statusResult.put("result", totalDocuments);
		
		return statusResult;
		
	}
	
	@GetMapping("/checkEmailExists")
	private boolean checkEmailExists(@RequestParam("email") String email) {

		FindIterable<Document> iterable = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME)
				.find(new Document("email", email));

		return iterable.first() != null;

	}

	private boolean checkUsernameExists(@RequestParam("username") String email) {

		FindIterable<Document> iterable = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME)
				.find(new Document("username", email));

		return iterable.first() != null;

	}

	private boolean isValidEmail(String email) {
		String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\." + "[a-zA-Z0-9_+&*-]+)*@" + "(?:[a-zA-Z0-9-]+\\.)+[a-z"
				+ "A-Z]{2,7}$";

		Pattern pat = Pattern.compile(emailRegex);
		if (email == null)
			return false;
		return pat.matcher(email).matches();
	}

	private String generateUsername(String name) {
		
		int min = 1;
		int max = 9999999;

		try {
			String firstName = name.substring(0, name.contains(" ") ? name.indexOf(" ") : name.length());
			
			return firstName + (int)(Math.random()*(max - min + 1)+ min);
		} catch (Exception e) {
			
			e.printStackTrace();
			
			return "User" + (int)(Math.random()*(max - min + 1)+ min);
		}

	}

	private String generatePasswordFromDOB(String dob) {

		String password = "";

		for (int i = 0; i < dob.length(); i++) {

			try {

				Integer.parseInt(dob.charAt(i) + "");

				password += dob.charAt(i);

			} catch (Exception e) {
			}

		}

		return password == "" ? generateRandomPassword(6) : password;

	}

	private String generateRandomPassword(int n) {

		String AlphaNumericString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ" + "0123456789" + "abcdefghijklmnopqrstuvxyz";

		StringBuilder sb = new StringBuilder(n);

		for (int i = 0; i < n; i++) {

			int index = (int) (AlphaNumericString.length() * Math.random());

			sb.append(AlphaNumericString.charAt(index));
		}

		return sb.toString();
	}

}
