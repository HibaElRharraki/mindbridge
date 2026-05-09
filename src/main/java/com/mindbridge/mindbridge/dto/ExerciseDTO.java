package com.mindbridge.mindbridge.dto;

import com.mindbridge.mindbridge.model.*;
import lombok.Builder;
import lombok.Data;
import java.util.UUID;

@Data
@Builder
public class ExerciseDTO {
    private UUID id;
    private String titre;
    private ExerciseTypeEnum type;
    private DifficulteEnum difficulte;
    private ProfilEnum profilCible;
    private String contenu;
    private String imagePath;
    private String audioPath;
}
