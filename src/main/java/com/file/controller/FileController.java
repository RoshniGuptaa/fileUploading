package com.file.controller;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.file.payload.FileResponse;
import com.file.services.FileService;

@RestController
@RequestMapping("/file")
public class FileController {

	@Autowired
	private FileService fileService;
	@Value("${project.image}")
	private String path;
	
	private Logger  logger=  LoggerFactory.getLogger(FileController.class);
	
	@PostMapping("/upload")
	public ResponseEntity<FileResponse> fileUpload(@RequestParam("image") MultipartFile image)
	{
		String fileName;
		try {
			fileName = this.fileService.uploadImage(path, image);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return new ResponseEntity<>(new FileResponse(null,"Image is not uploaded due to some error"),HttpStatus.INTERNAL_SERVER_ERROR);
			
		}
		
		return new ResponseEntity<>(new FileResponse(fileName,"Image is successfully uploaded"),HttpStatus.OK);
	}
	
	
	//Uploading Multiple files ......
	
	@PostMapping("/upload-files")
	public ResponseEntity<?>uploadMultipleFiles(@RequestParam("images")MultipartFile[] files){
         String fileNames="";
		try {
			for(MultipartFile file:files) {
			fileNames=fileNames+" "+this.fileService.uploadImage(path, file);
			}
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			return new ResponseEntity<>(new FileResponse(null, "File not uploaded due to some error"),HttpStatus.INTERNAL_SERVER_ERROR);
		}

		
		this.logger.info("{} number of files uploaded", files.length);
		return new ResponseEntity<>(new FileResponse(fileNames,"Files are successfully uploaded"),HttpStatus.OK);
	}
}
