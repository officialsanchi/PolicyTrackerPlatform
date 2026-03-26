package com.chidinma.Policy.Tracker.Platform.config;

import com.chidinma.Policy.Tracker.Platform.enums.PolicyEvent;
import com.chidinma.Policy.Tracker.Platform.enums.PolicyStatus;
import org.springframework.context.annotation.Configuration;

import java.util.EnumSet;

@Configuration
@EnableStateMachineFactory
public class PolicyStateMachineConfig extends StateMachineConfigurerAdapter<PolicyStatus, PolicyEvent>{

    @Override
    public void configure(StateMachineStateConfigurer<PolicyStatus, PolicyEvent> states) throws Exception {
        states
                .withStates()
                .initial(PolicyStatus.DRAFT)
                .states(EnumSet.allOf(PolicyStatus.class))
                .end(PolicyStatus.ASSENTED)
                .end(PolicyStatus.REJECTED)
                .end(PolicyStatus.REPEALED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<PolicyStatus, PolicyEvent> transitions) throws Exception {
        transitions
                // Draft to Proposed
                .withExternal()
                .source(PolicyStatus.DRAFT).target(PolicyStatus.PROPOSED)
                .event(PolicyEvent.INTRODUCE)
                .guard(new SponsorValidationGuard())

                // Proposed to Committee
                .and().withExternal()
                .source(PolicyStatus.PROPOSED).target(PolicyStatus.COMMITTEE_REVIEW)
                .event(PolicyEvent.REFER_TO_COMMITTEE)

                // Committee can go multiple ways
                .and().withExternal()
                .source(PolicyStatus.COMMITTEE_REVIEW).target(PolicyStatus.PUBLIC_CONSULTATION)
                .event(PolicyEvent.OPEN_CONSULTATION)

                .and().withExternal()
                .source(PolicyStatus.COMMITTEE_REVIEW).target(PolicyStatus.HOUSE_REVIEW)
                .event(PolicyEvent.COMMITTEE_APPROVE)

                .and().withExternal()
                .source(PolicyStatus.COMMITTEE_REVIEW).target(PolicyStatus.REJECTED)
                .event(PolicyEvent.COMMITTEE_REJECT)

                // Public consultation
                .and().withExternal()
                .source(PolicyStatus.PUBLIC_CONSULTATION).target(PolicyStatus.HOUSE_REVIEW)
                .event(PolicyEvent.CLOSE_CONSULTATION)

                // Legislative flow
                .and().withExternal()
                .source(PolicyStatus.HOUSE_REVIEW).target(PolicyStatus.SENATE_REVIEW)
                .event(PolicyEvent.HOUSE_PASS)

                .and().withExternal()
                .source(PolicyStatus.HOUSE_REVIEW).target(PolicyStatus.REJECTED)
                .event(PolicyEvent.HOUSE_REJECT)

                .and().withExternal()
                .source(PolicyStatus.SENATE_REVIEW).target(PolicyStatus.CONFERENCE)
                .event(PolicyEvent.SENATE_AMEND)

                .and().withExternal()
                .source(PolicyStatus.SENATE_REVIEW).target(PolicyStatus.APPROVED)
                .event(PolicyEvent.SENATE_PASS)

                .and().withExternal()
                .source(PolicyStatus.SENATE_REVIEW).target(PolicyStatus.REJECTED)
                .event(PolicyEvent.SENATE_REJECT)

                // Conference committee
                .and().withExternal()
                .source(PolicyStatus.CONFERENCE).target(PolicyStatus.APPROVED)
                .event(PolicyEvent.CONFERENCE_RESOLVE)

                // Executive review
                .and().withExternal()
                .source(PolicyStatus.APPROVED).target(PolicyStatus.EXECUTIVE_REVIEW)
                .event(PolicyEvent.SUBMIT_TO_EXECUTIVE)

                .and().withExternal()
                .source(PolicyStatus.EXECUTIVE_REVIEW).target(PolicyStatus.ASSESSED)
                .event(PolicyEvent.EXECUTIVE_SIGN)

                .and().withExternal()
                .source(PolicyStatus.EXECUTIVE_REVIEW).target(PolicyStatus.REJECTED)
                .event(PolicyEvent.EXECUTIVE_VETO)

                // Implementation
                .and().withExternal()
                .source(PolicyStatus.ASSESSED).target(PolicyStatus.IMPLEMENTATION)
                .event(PolicyEvent.BEGIN_IMPLEMENTATION)

                .and().withExternal()
                .source(PolicyStatus.IMPLEMENTATION).target(PolicyStatus.EVALUATION)
                .event(PolicyEvent.COMPLETE_IMPLEMENTATION)

                .and().withExternal()
                .source(PolicyStatus.EVALUATION).target(PolicyStatus.REPEALED)
                .event(PolicyEvent.REPEAL);
    }
}
