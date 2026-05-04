package com.springrest.crecomonline.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.bson.BsonDocument;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.BasicDBObject;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import com.springrest.crecomonline.params.Params;

import jakarta.websocket.server.PathParam;

@RestController
@RequestMapping("/exams")
@CrossOrigin("*")
public class ExamsController {

	@Autowired
	private MongoTemplate mongoTemplate;

	@PostMapping(path = "/createTest", consumes = "application/json")
	public HashMap<String, Object> createTest(HttpEntity<String> httpEntity) {

		String testDetails = httpEntity.getBody();

		HashMap<String, Object> statusResult = new HashMap<>();

		try {

			JSONObject jsonObject = new JSONObject(testDetails);

			MongoCollection<Document> tests = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			Document document = new Document();

			Set<String> keyset = jsonObject.keySet();
			Iterator<String> keys = keyset.iterator();

			while (keys.hasNext()) {

				String key = keys.next();

				if (key.equals("questions")) {

					JSONArray questionsArr = (JSONArray) jsonObject.get("questions");

					List<Document> jsonList = new ArrayList<Document>();

					for (int i = 0; i < questionsArr.length(); i++) {

						Document jsnObject = Document.parse(questionsArr.get(i).toString());

						jsonList.add(jsnObject);

					}

					document.put(key, jsonList);

					continue;
				}

				if (key.equals("details")) {

					JSONObject detailsObj = (JSONObject) jsonObject.get("details");

					Document jsnObject = Document.parse(detailsObj.toString());

					document.put(key, jsnObject);

					continue;
				}

				document.put(key, jsonObject.get(key));

			}

			InsertOneResult result = tests.insertOne(document);

			if (result.wasAcknowledged()) {

				statusResult.put("success", true);
				statusResult.put("insertedId", result.getInsertedId());

			} else {
				statusResult.put("success", false);
			}

		} catch (Exception e) {

			statusResult.put("success", false);
			statusResult.put("err", e.getMessage());

		}

		return statusResult;

	}

	@PostMapping(path = "/createPracticePaper", consumes = "application/json")
	public HashMap<String, Object> createPracticePaper(HttpEntity<String> httpEntity) {

		String testDetails = httpEntity.getBody();

		HashMap<String, Object> statusResult = new HashMap<>();

		try {

			JSONObject jsonObject = new JSONObject(testDetails);

			MongoCollection<Document> tests = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

			Document document = new Document();

			Set<String> keyset = jsonObject.keySet();
			Iterator<String> keys = keyset.iterator();

			while (keys.hasNext()) {

				String key = keys.next();

				if (key.equals("questions")) {

					JSONArray questionsArr = (JSONArray) jsonObject.get("questions");

					List<Document> jsonList = new ArrayList<Document>();

					for (int i = 0; i < questionsArr.length(); i++) {

						Document jsnObject = Document.parse(questionsArr.get(i).toString());

						jsonList.add(jsnObject);

					}

					document.put(key, jsonList);

					continue;
				}

				if (key.equals("details")) {

					JSONObject detailsObj = (JSONObject) jsonObject.get("details");

					Document jsnObject = Document.parse(detailsObj.toString());

					document.put(key, jsnObject);

					continue;
				}

				document.put(key, jsonObject.get(key));

			}

			InsertOneResult result = tests.insertOne(document);

			if (result.wasAcknowledged()) {

				statusResult.put("success", true);
				statusResult.put("insertedId", result.getInsertedId());

			} else {
				statusResult.put("success", false);
			}

		} catch (Exception e) {

			statusResult.put("success", false);
			statusResult.put("err", e.getMessage());

		}

		return statusResult;

	}

	@GetMapping("/getTests")
	public List<Document> getAllTests() {

		// HashMap<String, Object> statusResult = new HashMap<>();

		List<Document> testsList = new ArrayList<>();

		MongoCollection<Document> testsCollection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

		FindIterable<Document> iterDoc = testsCollection.find();

		for (Document doc : iterDoc) {
			doc.replace("_id", doc.getObjectId("_id").toHexString());
			testsList.add(doc);
		}

		return testsList;
	}
	
	@GetMapping("/getPracticePapers")
	public List<Document> getAllPracticePapers() {

		// HashMap<String, Object> statusResult = new HashMap<>();

		List<Document> testsList = new ArrayList<>();

		MongoCollection<Document> testsCollection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

		FindIterable<Document> iterDoc = testsCollection.find();

		for (Document doc : iterDoc) {
			doc.replace("_id", doc.getObjectId("_id").toHexString());
			testsList.add(doc);
		}

		return testsList;
	}

	@PostMapping("/toggleExamStatus")
	public HashMap<String, Object> toggleExamStatus(@RequestParam("examType") String examType,
			@RequestParam("examId") String examId, @RequestParam("isActive") boolean isActive) {

		HashMap<String, Object> statusResult = new HashMap<>();

		MongoCollection<Document> collection;

		switch (examType) {

		case "test":

			collection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			break;

		case "practice_paper":

			collection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

			break;

		default:

			statusResult.put("success", false);
			statusResult.put("err", "Parameter examType value should be 'test' or 'practice_paper'");

			return statusResult;

		}

		ObjectId objectId = new ObjectId(examId);

		Document filter = new Document("_id", objectId);

		Document update = new Document("$set", new Document("isActive", isActive));

		UpdateResult result = collection.updateOne(filter, update);

		if (result.wasAcknowledged()) {

			statusResult.put("success", true);
			statusResult.put("result", result);

		} else {

			statusResult.put("success", false);

		}

		return statusResult;

	}

	@GetMapping("/getExam")
	public HashMap<String, Object> getExam(@RequestParam("examType") String examType,
			@RequestParam("examId") String examId) {

		HashMap<String, Object> statusResult = new HashMap<>();

		MongoCollection<Document> collection;

		switch (examType) {

		case "test":

			collection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			break;

		case "practice_paper":

			collection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

			break;

		default:

			statusResult.put("success", false);
			statusResult.put("err", "Parameter examType value should be 'test' or 'practice_paper'");

			return statusResult;

		}

		Bson filter = Filters.eq("_id", new ObjectId(examId));

		FindIterable<Document> documents = collection.find(filter);

		MongoCursor<Document> cursor = documents.iterator();

		if (cursor.hasNext()) {

			Document resultDoc = cursor.next();

			resultDoc.replace("_id", resultDoc.getObjectId("_id").toHexString());

			statusResult.put("success", true);
			statusResult.put("result", resultDoc);

		} else {

			statusResult.put("success", false);
			statusResult.put("err", "No Document found with this id");

		}

		return statusResult;

	}

	@PostMapping("/updateExam")
	public HashMap<String, Object> updateExam(@RequestParam("examType") String examType,
			@RequestParam("examId") String examId, HttpEntity<String> httpEntity) {

		HashMap<String, Object> statusResult = new HashMap<>();

		MongoCollection<Document> collection;

		switch (examType) {

		case "test":

			collection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			break;

		case "practice_paper":

			collection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

			break;

		default:

			statusResult.put("success", false);
			statusResult.put("err", "Parameter examType value should be 'test' or 'practice_paper'");

			return statusResult;

		}

		String testDetails = httpEntity.getBody();

		Document document = new Document();

		try {

			JSONObject jsonObject = new JSONObject(testDetails);

			MongoCollection<Document> tests = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			Set<String> keyset = jsonObject.keySet();
			Iterator<String> keys = keyset.iterator();

			while (keys.hasNext()) {

				String key = keys.next();

				if (key.equals("questions")) {

					JSONArray questionsArr = (JSONArray) jsonObject.get("questions");

					List<Document> jsonList = new ArrayList<Document>();

					for (int i = 0; i < questionsArr.length(); i++) {

						Document jsnObject = Document.parse(questionsArr.get(i).toString());

						jsonList.add(jsnObject);

					}

					document.put(key, jsonList);

					continue;
				}

				if (key.equals("details")) {

					JSONObject detailsObj = (JSONObject) jsonObject.get("details");

					Document jsnObject = Document.parse(detailsObj.toString());

					document.put(key, jsnObject);

					continue;
				}

				document.put(key, jsonObject.get(key));

			}

		} catch (Exception e) {

			statusResult.put("success", false);
			statusResult.put("err", e.getMessage());

			return statusResult;

		}

		ObjectId objectId = new ObjectId(examId);

		Document filter = new Document("_id", objectId);

		Document update = new Document("$set", document);

		UpdateResult result = collection.updateOne(filter, update);

		if (result.wasAcknowledged()) {

			statusResult.put("success", true);
			statusResult.put("result", result);

		} else {

			statusResult.put("success", false);

		}

		return statusResult;

	}

	@DeleteMapping("/deleteExam")
	public HashMap<String, Object> deleteExam(@RequestParam("examType") String examType,
			@RequestParam("examId") String examId) {

		HashMap<String, Object> statusResult = new HashMap<>();

		MongoCollection<Document> collection;

		switch (examType) {

		case "test":

			collection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			break;

		case "practice_paper":

			collection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

			break;

		default:

			statusResult.put("success", false);
			statusResult.put("err", "Parameter examType value should be 'test' or 'practice_paper'");

			return statusResult;

		}

		DeleteResult result = collection.deleteOne(new Document("_id", new ObjectId(examId)));

		if (result.wasAcknowledged()) {

			statusResult.put("success", true);
			statusResult.put("result", result);

		} else {

			statusResult.put("success", false);

		}

		return statusResult;

	}

	@GetMapping("/getActiveTests")
	public List<Document> getActiveTests() {

		// HashMap<String, Object> statusResult = new HashMap<>();

		List<Document> testsList = new ArrayList<>();

		MongoCollection<Document> testsCollection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

		BasicDBObject whereQuery = new BasicDBObject();
		whereQuery.put("isActive", true);

		FindIterable<Document> iterDoc = testsCollection.find(whereQuery);

		for (Document doc : iterDoc) {
			doc.replace("_id", doc.getObjectId("_id").toHexString());
			testsList.add(doc);
		}

		return testsList;

	}
	
	@GetMapping("/getActivePracticePapers")
	public List<Document> getActivePracticePapers() {

		// HashMap<String, Object> statusResult = new HashMap<>();

		List<Document> testsList = new ArrayList<>();

		MongoCollection<Document> testsCollection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

		BasicDBObject whereQuery = new BasicDBObject();
		whereQuery.put("isActive", true);

		FindIterable<Document> iterDoc = testsCollection.find(whereQuery);

		for (Document doc : iterDoc) {
			doc.replace("_id", doc.getObjectId("_id").toHexString());
			testsList.add(doc);
		}

		return testsList;

	}

	@GetMapping("/getExamInstructions")
	public HashMap<String, Object> getExamInstructions(@RequestParam("examType") String examType) {

		HashMap<String, Object> statusResult = new HashMap<>();

		MongoCollection<Document> collection = mongoTemplate.getCollection(Params.PARAMS_COLLECTION_NAME);

		Document document = collection.find().first();

		try {

			Document obj = (Document) document.get("exam_instructions");

			statusResult.put("success", true);
			statusResult.put("result", obj.getString(examType));

		} catch (Exception e) {

			statusResult.put("success", false);
			statusResult.put("err", e.getMessage());

		}

		return statusResult;

	}

	@PostMapping(path = "/submitExam", consumes = "application/json")
	public HashMap<String, Object> submitExam(@RequestParam("examType") String examType,
			@RequestParam("examId") String examId, HttpEntity<String> httpEntity) {

		HashMap<String, Object> statusResult = new HashMap<>();

		String submissionDetails = httpEntity.getBody();

		try {

			JSONObject jsonObject = new JSONObject(submissionDetails);

			MongoCollection<Document> collection;

			switch (examType) {

			case "test":

				collection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

				break;

			case "practice_paper":

				collection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

				break;

			default:

				statusResult.put("success", false);
				statusResult.put("err", "Parameter examType value should be 'test' or 'practice_paper'");

				return statusResult;

			}

			Document document = new Document();

			Set<String> keyset = jsonObject.keySet();
			Iterator<String> keys = keyset.iterator();

			while (keys.hasNext()) {

				String key = keys.next();

				if (key.equals("questions")) {

					JSONArray questionsArr = (JSONArray) jsonObject.get("questions");

					List<Document> jsonList = new ArrayList<Document>();

					for (int i = 0; i < questionsArr.length(); i++) {

						Document jsnObject = Document.parse(questionsArr.get(i).toString());

						jsonList.add(jsnObject);

					}

					document.put(key, jsonList);

					continue;
				}

				if (key.equals("submittedBy")) {

					JSONObject obj = (JSONObject) jsonObject.get("submittedBy");

					Document jsnObject = Document.parse(obj.toString());

					document.put(key, jsnObject);

					continue;
				}

				if (key.equals("submittionDetails")) {

					JSONObject obj = (JSONObject) jsonObject.get("submittionDetails");

					Document jsnObject = Document.parse(obj.toString());

					document.put(key, jsnObject);

					continue;
				}
				
				if (key.equals("examDetails")) {

					JSONObject obj = (JSONObject) jsonObject.get("examDetails");

					Document jsnObject = Document.parse(obj.toString());

					document.put(key, jsnObject);

					continue;
				}

				document.put(key, jsonObject.get(key));

			}

			document.put("_id", new ObjectId());

			Bson filter = Filters.eq("_id", new ObjectId(examId));
			
			Document examDoc = collection.find(filter).first();

			if (!examDoc.containsKey("submissions")) {
				
				Document update = new Document("$set", new Document("submissions", new ArrayList<>()));
			    UpdateResult result = collection.updateOne(filter, update);
				
			}

			Bson update = Updates.push("submissions", document);

			UpdateResult result = collection.updateOne(filter, update);

			if (result.wasAcknowledged()) {
				
				JSONObject userDetails = (JSONObject) jsonObject.get("submittedBy");
			
				HashMap<String, Object> studentProfileSubmissionResult = addSubmissionToStudentProfile(userDetails.getString("email"), document);

				statusResult.put("success", true);
				statusResult.put("result", result);
				statusResult.put("submissionId", document.getObjectId("_id").toHexString());
				statusResult.put("studentProfileSubmissionResult", studentProfileSubmissionResult);

			} else {

				statusResult.put("success", false);

			}

		} catch (Exception e) {

			statusResult.put("success", false);
			statusResult.put("err", e.getMessage());

		}

		return statusResult;

	}
	
	@GetMapping("/getSubmission")
	public HashMap<String, Object> getSubmission(@RequestParam("examType") String examType,
			@RequestParam("examId") String examId, @RequestParam("submissionId") String submissionId) {

		HashMap<String, Object> statusResult = new HashMap<>();

		MongoCollection<Document> collection;

		switch (examType) {

		case "test":

			collection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			break;

		case "practice_paper":

			collection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

			break;

		default:

			statusResult.put("success", false);
			statusResult.put("err", "Parameter examType value should be 'test' or 'practice_paper'");

			return statusResult;

		}

		Bson filter = Filters.eq("_id", new ObjectId(examId));

		FindIterable<Document> documents = collection.find(filter);

		MongoCursor<Document> cursor = documents.iterator();

		if (cursor.hasNext()) {

			Document resultDoc = cursor.next();

			Object obj = resultDoc.get("submissions");

			ArrayList<Document> submissions = (ArrayList<Document>) obj;

			for (Document submission : submissions) {

				if (submission.getObjectId("_id").equals(new ObjectId(submissionId))) {
					
					submission.replace("_id", submission.getObjectId("_id").toHexString());

					statusResult.put("success", true);
					statusResult.put("result", submission);

					return statusResult;

				}

			}

			statusResult.put("success", false);
			statusResult.put("err", "No Document found with this id");

		} else {

			statusResult.put("success", false);
			statusResult.put("err", "No Document found with this id");

		}

		return statusResult;

	}
	
	@GetMapping("/getExamSubmissions")
	public HashMap<String, Object> getExamSubmissions(@RequestParam("examType") String examType,
			@RequestParam("examId") String examId) {

		HashMap<String, Object> statusResult = new HashMap<>();

		MongoCollection<Document> collection;

		switch (examType) {

		case "test":

			collection = mongoTemplate.getCollection(Params.TESTS_COLLECTION_NAME);

			break;

		case "practice_paper":

			collection = mongoTemplate.getCollection(Params.PRACTICE_PAPERS_COLLECTION_NAME);

			break;

		default:

			statusResult.put("success", false);
			statusResult.put("err", "Parameter examType value should be 'test' or 'practice_paper'");

			return statusResult;

		}

		Bson filter = Filters.eq("_id", new ObjectId(examId));

		FindIterable<Document> documents = collection.find(filter);

		MongoCursor<Document> cursor = documents.iterator();

		if (cursor.hasNext()) {

			Document resultDoc = cursor.next();

			Object obj = resultDoc.get("submissions");

			ArrayList<Document> submissions = (ArrayList<Document>) obj;
			
			for(Document submission: submissions) {
				
				submission.replace("_id", submission.getObjectId("_id").toString());
			
			}
		
			statusResult.put("success", true);
			statusResult.put("result", submissions); 

		} else {

			statusResult.put("success", false);
			statusResult.put("err", "No Document found with this id");

		}

		return statusResult;

	}

	private HashMap<String, Object> addSubmissionToStudentProfile(String UserEmail, Document document) {

		MongoCollection<Document> collection = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME);

		HashMap<String, Object> statusResult = new HashMap<>();
		
		document.put("idStr", document.getObjectId("_id").toHexString());

		try {

			Bson filter = Filters.eq("email", UserEmail);
			
			Document studentDoc = collection.find(filter).first();

			if (!studentDoc.containsKey("submissions")) {
				
				Document update = new Document("$set", new Document("submissions", new ArrayList<>()));
			    UpdateResult result = collection.updateOne(filter, update);
				
			}

			Bson update = Updates.push("submissions", document);

			UpdateResult result = collection.updateOne(filter, update);

			if (result.wasAcknowledged()) {

				statusResult.put("success", true);
				statusResult.put("result", result);
				statusResult.put("submissionId", document.getObjectId("_id").toHexString());

			} else {

				statusResult.put("success", false);

			}

		} catch (Exception e) {

			statusResult.put("success", false);
			statusResult.put("err", e.getMessage());

		}

		return statusResult;
		
	}
	
	@GetMapping("/checkSubmissionExists")
	public HashMap<String, Object> checkSubmissionExists(@RequestParam("email") String email, @RequestParam("examId") String examId) {
		
		HashMap<String, Object> statusResult = new HashMap<>();
		
		try {
			
			FindIterable<Document> iterable = mongoTemplate.getCollection(Params.USERS_COLLECTION_NAME)
					.find(new Document("email", email));

			Document doc = iterable.first();
			
			ArrayList<Document> submissions = doc.get("submissions", new ArrayList<>());
			
			for(Document submission : submissions) {
				
				Document examDetails = (Document) submission.get("examDetails");
				
				System.out.println("Checking " + examDetails.getString("examId") + " - " + examId);
				
				if(examDetails.getString("examId").equals(examId)) {
										
					statusResult.put("success", true);
					statusResult.put("result", true);
					
					return statusResult;
					
				}
				
			}
			
			statusResult.put("success", true);
			statusResult.put("result", false);		
			
			return statusResult;
			
		}catch(Exception e) {
			
			statusResult.put("success", false);
			
			return statusResult;
			
		}
		
	}

}
