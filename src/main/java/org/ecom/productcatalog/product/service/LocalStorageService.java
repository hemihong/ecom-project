package org.ecom.productcatalog.product.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Service
public class LocalStorageService implements StorageService {

    private static final String UPLOAD_DIR = "uploads/";

    @Override
    public String store(MultipartFile file, String folder) throws IOException {
        File dir = new File(UPLOAD_DIR + folder);
        if (!dir.exists()) dir.mkdirs();

        String filePath = dir.getAbsolutePath() + "/" + file.getOriginalFilename();
        file.transferTo(new File(filePath));

        return "/uploads/" + folder + "/" + file.getOriginalFilename();
    }
}
