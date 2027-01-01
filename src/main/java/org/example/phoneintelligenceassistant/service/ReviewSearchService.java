package org.example.phoneintelligenceassistant.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import io.qdrant.client.QdrantClient;
import jakarta.annotation.PostConstruct;
import org.example.phoneintelligenceassistant.model.Review;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;
import java.util.List;

@Service
public class ReviewSearchService {

    private final EmbeddingModel embeddingModel;

    private final EmbeddingStore<TextSegment> embeddingStore;

    private final JsonMapper jsonMapper;

    private final Resource resource;

    private QdrantClient qdrantClient;

    public ReviewSearchService(EmbeddingModel embeddingModel, EmbeddingStore<TextSegment> embeddingStore,
                               QdrantClient qdrantClient,
                               JsonMapper jsonMapper,
                               @Value("classpath:reviews.json") Resource resource) {

        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.qdrantClient = qdrantClient;
        this.jsonMapper = jsonMapper;
        this.resource = resource;

    }

    @PostConstruct
    public void storeReviews() throws Exception {

        Review[] reviewsList = jsonMapper.readValue(resource.getInputStream(), Review[].class);

        long reviewsSize = qdrantClient.countAsync("phone-reviews").get();

        if (reviewsSize >= reviewsList.length) {
            System.out.println("Already stored");
            return;
        }

        List<String> ids = Arrays.stream(reviewsList).map(review -> String.valueOf(review.id())).toList();

        List<TextSegment> textSegments = Arrays.stream(reviewsList).map(review -> TextSegment.from(review.text())).toList();

        List<TextSegment> prefixedSegments = textSegments.stream().map(segment -> TextSegment.from("search_document: " + segment.text())).toList();

        System.out.println("Converting segments into Embeddings");

        int batch_size = 100;
        for (int i = 0; i < prefixedSegments.size(); i+=batch_size) {
            int end = Math.min(i+batch_size, prefixedSegments.size());

            System.out.println("Starting batch " + i);
            List<Embedding> embeddings = embeddingModel.embedAll(prefixedSegments.subList(i, end)).content();

            embeddingStore.addAll(ids.subList(i, end), embeddings, textSegments.subList(i , end));
        }

        System.out.println("Stored to embedding store" + textSegments.size());

    }

    public List<String> searchReviews(String query) {

        List<String> topMatchedReviews = findClosest(query, 10).stream()
                .map(embeddingMatch -> embeddingMatch.embedded().text())
                .toList();

        System.out.println(topMatchedReviews);

        return topMatchedReviews;
    }

    /** Gives back the matches with their ids, so that the caller can find the rating too. */
    public List<EmbeddingMatch<TextSegment>> findClosest(String topic, int count) {

        Embedding embedding = embeddingModel.embed("search_query: " + topic).content();

        EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                .queryEmbedding(embedding)
                .maxResults(count)
                .build();

        return embeddingStore.search(searchRequest).matches();
    }

}
