package org.bitbucket.marrs.sico.actor.lib.base;

public enum DomainPort {
    ETHICS("ethics", "Ethics"),
    AFFORDANCES("affordances", "Affordances"),
    AESTHETICS("aesthetics", "Aesthetics"),
    EPISTEMICS("epistemics", "Epistemics");

    public final String inputName;
    public final String inputNameTotal;
    public final String inputDisplayName;
    public final String inputDisplayNameTotal;
    public final String outputName;
    public final String outputNameTotal;
    public final String outputDisplayName;
    public final String outputDisplayNameTotal;

    DomainPort(String fieldName, String displayName) {
        this.inputName = fieldName + "Input";
        this.inputNameTotal = fieldName + "InputTotal";
        this.inputDisplayName = displayName;
        this.inputDisplayNameTotal = displayName + " total";
        this.outputName = fieldName + "Output";
        this.outputNameTotal = fieldName + "OutputTotal";
        this.outputDisplayName = displayName;
        this.outputDisplayNameTotal = displayName + " total";
    }
}