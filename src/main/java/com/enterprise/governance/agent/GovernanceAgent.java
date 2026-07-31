package com.enterprise.governance.agent;

public interface GovernanceAgent<I, O> {
    String name();

    O execute(I input);
}
