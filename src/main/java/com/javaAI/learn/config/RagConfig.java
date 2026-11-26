package com.javaAI.learn.config;

import java.util.List;
import java.util.concurrent.ExecutionException;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.javaAI.learn.services.RagService;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pgvector.PgVectorEmbeddingStore;
import dev.langchain4j.store.embedding.qdrant.QdrantEmbeddingStore;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Collections.Distance;
import io.qdrant.client.grpc.Collections.VectorParams;

@Configuration
public class RagConfig {
	@Bean
	public EmbeddingStore<TextSegment> pgvectorEmbeddingStore() {
		return PgVectorEmbeddingStore.builder()
				.host("localhost")
				.port(5433)
				.database("vectordb")
				.user("postgres")
				.password("postgres")
				.table("rag_embeddings")
				.dimension(1024)
				.build();
	}

	String collectionName = "qdrant-vectordb";

	@Bean
	public QdrantClient qdrantClient() throws ExecutionException, InterruptedException {
		// 1. Initialize the client using gRPC channel
		QdrantClient client = new QdrantClient(
				QdrantGrpcClient.newBuilder("localhost", 6334, false).build()
		);

		List<String> collections = client.listCollectionsAsync().get();
		boolean collectionExists = collections.contains(collectionName);
		
		if (!collectionExists) {
			client.createCollectionAsync(collectionName, VectorParams.newBuilder()
					.setSize(1024) // Set to match your embedding dimensions
					.setDistance(Distance.Cosine) // Match your distance metric
					.build()).get();
		}
		
		return client;
	}

	@Bean
	public EmbeddingStore<TextSegment> qdrantEmbeddingStore() {
		return QdrantEmbeddingStore.builder()
				.host("localhost")
				.port(6334)
				.collectionName(collectionName)
				.useTls(false)
				.build();
	}

	@Bean
	CommandLineRunner ingestOnStartUp(RagService ragService) {
		return (String[] args) -> ragService.ingest();
	}
}
