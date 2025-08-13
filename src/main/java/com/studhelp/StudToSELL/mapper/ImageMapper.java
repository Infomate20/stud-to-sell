package com.studhelp.StudToSELL.mapper;

import com.studhelp.StudToSELL.dto.ImageDTO;
import com.studhelp.StudToSELL.entity.Image;
import org.springframework.stereotype.Component;

@Component
public class ImageMapper {

    public ImageDTO toDTO(Image image) {
        if (image == null) return null;

        ImageDTO dto = new ImageDTO();
        dto.setId(image.getId());
        dto.setNomFichier(image.getNomFichier());
        dto.setUrl("/api/images/" + image.getId()); // URL pour récupérer l'image
        dto.setTypeContenu(image.getTypeContenu());
        dto.setTaille(image.getTaille());
        dto.setDescription(image.getDescription());
        dto.setEstPrincipale(image.getEstPrincipale());

        return dto;
    }
}
