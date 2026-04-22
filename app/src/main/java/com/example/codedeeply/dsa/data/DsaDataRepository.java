// DSA/DataRepository.java
package com.example.codedeeply.dsa.data;

import com.example.codedeeply.dsa.models.*;
import com.google.firebase.firestore.*;
import java.util.*;

public class DsaDataRepository {
    private static DsaDataRepository instance;
    private FirebaseFirestore db;
    private Map<String, DSATopic> topicCache = new HashMap<>();
    private Map<String, DSAProblem> problemCache = new HashMap<>();

    private DsaDataRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized DsaDataRepository getInstance() {
        if (instance == null) {
            instance = new DsaDataRepository();
        }
        return instance;
    }

    public void loadTopic(String topicId, OnDataLoaded<DSATopic> callback) {
        if (topicCache.containsKey(topicId)) {
            callback.onSuccess(topicCache.get(topicId));
            return;
        }

        db.collection("dsa_topics").document(topicId)
            .get()
            .addOnSuccessListener(doc -> {
                DSATopic topic = doc.toObject(DSATopic.class);
                if (topic != null) {
                    topicCache.put(topicId, topic);
                    callback.onSuccess(topic);
                } else {
                    callback.onError("Topic not found");
                }
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void loadProblemsByTopic(String topicId, OnDataLoaded<List<DSAProblem>> callback) {
        db.collection("dsa_problems")
            .whereEqualTo("topicId", topicId)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<DSAProblem> problems = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    DSAProblem problem = doc.toObject(DSAProblem.class);
                    if (problem != null) {
                        problems.add(problem);
                        problemCache.put(problem.getId(), problem);
                    }
                }
                callback.onSuccess(problems);
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
    public void loadAllTopics(OnDataLoaded<List<DSATopic>> callback) {
        db.collection("dsa_topics")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<DSATopic> topics = new ArrayList<>();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    DSATopic topic = doc.toObject(DSATopic.class);
                    if (topic != null) {
                        topic.setId(doc.getId());
                        topics.add(topic);
                        topicCache.put(doc.getId(), topic);
                    }
                }
                callback.onSuccess(topics);
            })
            .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
    public interface OnDataLoaded<T> {
        void onSuccess(T data);
        void onError(String message);
    }
}
