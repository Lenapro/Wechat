package com.quest.etna.config;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import javax.annotation.PostConstruct;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FilesStorageService implements  ImageStorageService {
    
    private final Path root = Paths.get("/Users/myimgatchango/Desktop/group-1001267/Projet_libre/quest_web_java/src/main/java/com/quest/etna/image");

    @Override
    public void init() {
        try {
            Files.createDirectories(root); // créer le dossier
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'init'");
    }

    @Override
    public String save(MultipartFile file) {
        init();
        try {
            Files.copy(file.getInputStream(), this.root.resolve(file.getOriginalFilename()));
        }
        catch(IOException e) {
            throw new RuntimeException(e);
        }
        return this.root.resolve(file.getOriginalFilename()).toString();
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'save'");
    }

    @Override
    public Resource load(String filename) {
        Path file = root.resolve(filename);
        Resource resource = null;
        try {
            resource = new UrlResource(file.toUri());
        }
        catch(MalformedURLException e) {
            throw new RuntimeException(e);
        }
        
        if(resource.exists() || resource.isReadable()){
            return resource;
        } else {
            throw new RuntimeException("Ne peut pas lire ce fichier");
        }
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'load'");
    }
    
    @Override
    public void deleteAll() {
        try {
            Files.walk(root)
                .filter(Files::isRegularFile)
                .map(Path::toFile)
                .forEach(File::delete);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Stream<Path> loadAll() {
        try {
            return Files.walk(this.root, 1).filter(path -> !path.equals(this.root)).map(this.root::relativize);
        } 
        catch(IOException e) {
            throw new RuntimeException(e);
        }
        // TODO Auto-generated method stub
        //throw new UnsupportedOperationException("Unimplemented method 'loadAll'");
    }

    @PostConstruct
    public void deleteAllOnStartup() {
        deleteAll();
    }
    
}
