package com.javaAI.learn.tools;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Component;

import dev.langchain4j.agent.tool.Tool;

@Component
public class FileWriteTool {
	@Tool("creates new file and writes to it")
	public void writeToFile(String content, String fileName) throws IOException {
		IO.println("writing to file.............");
		
		String pathString = "src/main/resources/files/"+fileName;
		Path path = Path.of(pathString);
		Files.createDirectories(path.getParent()); 
		
		FileWriter fileWriter = new FileWriter(pathString);
		fileWriter.write(content);
		fileWriter.close();
		IO.println("File writing completed!");
	}
}
