package com.facebook.data.service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.facebook.data.entity.Data;
import com.facebook.data.exception.DataException;
import com.facebook.data.repository.DataRepository;

@Service("dataService")
@Transactional
public class DataServiceImpl implements DataService {

    @Autowired
    private DataRepository dataRepository;

    @Autowired
    private Environment environment;

    @Override
    public String save(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String path = environment.getProperty("storage.path") + fileName;

        try (InputStream is = file.getInputStream();
             OutputStream os = Files.newOutputStream(Path.of(path))) {

            long len = is.available();
            int megaByte = 1024 * 1024;

            for (int i = 0; i < len / megaByte; i++) {
                os.write(is.readNBytes(megaByte));
            }
            os.write(is.readNBytes((int) (len % megaByte)));
        }

        Data entity = new Data();
        entity.setFileName(fileName);
        entity.setLocation(path);
        entity.setLastUsedOn(LocalDate.now());

        // Save once, let JPA / MySQL auto-generate Long ID
        dataRepository.save(entity);

        return entity.getId().toString();
    }

    @Override
    public Resource fetch(String assetId) throws IOException {
        Long id;
        try {
            id = Long.parseLong(assetId);
        } catch (NumberFormatException e) {
            throw new DataException("SERVICE.INVALID_ID", HttpStatus.BAD_REQUEST);
        }

        Data entity = dataRepository.findById(id)
                .orElseThrow(() -> new DataException("SERVICE.NOT_FOUND", HttpStatus.NOT_FOUND));

        String fullFilePath = environment.getProperty("storage.path") + entity.getFileName();
        Path path = Path.of(fullFilePath);
        Resource file = new UrlResource(path.toUri());

        if (file.exists() && file.isReadable()) {
            return file;
        } else {
            throw new DataException("SERVICE.FILE_LOST", HttpStatus.NOT_FOUND);
        }
    }
}

