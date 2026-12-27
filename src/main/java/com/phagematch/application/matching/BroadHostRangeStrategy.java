package com.phagematch.application.matching;

import com.phagematch.domain.entities.BacterialIsolate;
import com.phagematch.domain.entities.CocktailProposal;
import com.phagematch.domain.entities.PhageStrain;
import com.phagematch.domain.entities.TherapyRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BroadHostRangeStrategy implements CocktailMatchingStrategy {

    public static final String STRATEGY_NAME = "BROAD_HOST_RANGE";

    private final PhageValidationPipeline validationPipeline;

    public BroadHostRangeStrategy(PhageValidationPipeline validationPipeline) {
        this.validationPipeline = validationPipeline;
    }

    @Override
    public String getStrategyName() {
        return STRATEGY_NAME;
    }

    @Override
    public CocktailProposal generateProposal(
        TherapyRequest request,
        BacterialIsolate isolate,
        List<PhageStrain> candidates
    ) {
        return CocktailMatchingSupport.buildProposal(
            STRATEGY_NAME,
            validationPipeline,
            request,
            isolate,
            candidates,
            phage -> CocktailMatchingSupport.isGenusMatch(phage, isolate)
        );
    }
}
