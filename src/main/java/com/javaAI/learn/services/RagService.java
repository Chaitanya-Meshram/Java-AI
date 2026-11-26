package com.javaAI.learn.services;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;

@Service
public class RagService {
	private final EmbeddingModel embeddingModel;
	private final EmbeddingStore<TextSegment> embeddingStore;
	
	public RagService(@Qualifier("mistralEmbeddingModel") EmbeddingModel embeddingModel, 
			@Qualifier("qdrantEmbeddingStore") EmbeddingStore<TextSegment> embeddingStore) {
		this.embeddingModel = embeddingModel;
		this.embeddingStore = embeddingStore;
	}
	
	public void ingest() {
		Document document = FileSystemDocumentLoader.loadDocument( Path.of("src/main/resources/docs/Chaitanya_Meshram_SDE_IITG.pdf") , 
				new ApachePdfBoxDocumentParser() );
		DocumentSplitter splitter = DocumentSplitters.recursive(300, 30);
		
		EmbeddingStoreIngestor.builder()
		.documentSplitter(splitter)
		.embeddingModel(embeddingModel)
		.embeddingStore(embeddingStore)
		.build()
		.ingest(document);
	}
	
	@Bean
	public ContentRetriever contentRetriever() {
		return EmbeddingStoreContentRetriever.builder()
				.embeddingModel(embeddingModel)
				.embeddingStore(embeddingStore)
				.maxResults(5)
				.minScore(0.6)
				.build();
	}
}
