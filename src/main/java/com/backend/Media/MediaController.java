package com.backend.Media;

import com.backend.Media.DTOs.MediaResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping(value = "/media", consumes = "multipart/form-data")
    public ResponseEntity<MediaResponse> uploadMedia(
            @RequestPart("file") MultipartFile file,
            @RequestParam("placement") String placement,
            @RequestParam(value = "sortOrder", required = false) Integer sortOrder,
            @RequestParam(value = "title", required = false) String title) {

        return ResponseEntity.ok(mediaService.uploadMedia(file, placement, sortOrder, title));
    }

    @GetMapping("/getmedia")
    public ResponseEntity<List<MediaResponse>> getMedia(@RequestParam("placement") String placement) {
        return ResponseEntity.ok(mediaService.getMedia(placement));
    }

}
