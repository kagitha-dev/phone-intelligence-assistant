package org.example.phoneintelligenceassistant.configuration;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Collections;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutionException;

@Configuration
public class EmbeddingStoreConfig {


    @Bean
    QdrantClient qdrantClient() {
        return  new QdrantClient(QdrantGrpcClient.newBuilder("localhost", 6334, false)
                .build());
    }

    @Bean
    EmbeddingStore<TextSegment> embeddingStore(QdrantClient qdrantClient) throws ExecutionException, InterruptedException {

        if (!qdrantClient.collectionExistsAsync("phone-reviews").get()) {
            qdrantClient.createCollectionAsync("phone-reviews",
                    Collections.VectorParams.newBuilder()
                            .setSize(768)
                            .setDistance(Collections.Distance.Cosine)
                            .build()).get();
        }

        return QdrantEmbeddingStore.builder()
                .client(qdrantClient)
                .collectionName("phone-reviews")
                .build();
    }

}
