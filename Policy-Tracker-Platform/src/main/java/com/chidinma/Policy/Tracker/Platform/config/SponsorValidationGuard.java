package com.chidinma.Policy.Tracker.Platform.config;


import com.chidinma.Policy.Tracker.Platform.enums.PolicyEvent;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;

import static com.sun.tools.javac.resources.CompilerProperties.Fragments.Guard;

public class SponsorValidationGuard  implements Guard<PolicyStatus, PolicyEvent>{
    @Override
    public boolean evaluate(StateContext<PolicyStatus, PolicyEvent> context) {
        // Validate that bill has required sponsor and metadata before introduction
        return context.getExtendedState().getVariables().containsKey("hasValidSponsor");
    }
}
