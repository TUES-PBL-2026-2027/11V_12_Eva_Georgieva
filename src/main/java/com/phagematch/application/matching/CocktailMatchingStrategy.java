package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.CocktailProposal;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.entities.TherapyRequest;

import java.util.List;

public interface CocktailMatchingStrategy {

    String getStrategyName();

    CocktailProposal generateProposal(
        TherapyRequest request,
        BacterialIsolate isolate,
        List<PhageStrain> candidates
    );
}
