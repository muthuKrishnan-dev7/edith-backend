package com.backend.Store.StoreProfile.DTOs;

public record ResponseStoreAboutAndContact(

//      --------------  Contact ---------------
        String phone,
        String email,
        String whatsappNumber,
        String instagramUrl,
        String facebookUrl,
        String xUrl,
        String youtubeUrl,
        String locationUrl,
//      --------------  About ---------------
        String aboutDescription,
        String addressLine,
        String city,
        String district,
        String state,
        String pincode,
        String country,
        String supportDays,
        String supportHours
) {
}

