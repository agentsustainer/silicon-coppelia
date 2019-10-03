package org.bitbucket.marrs.sico.selemca.entity;

import java.util.Set;

/**
 * Relation between 2 concepts in a concept-graph.
 * A relation is undirected, is identified by its 2 concepts and had a truth value.
 * The equals and hashCode are overwritten to work on only the identifier(s).
 */
public final class Edge {

    private String concept1;
    private String concept2;
    private double strength;
    private double truthValue;

    public Edge() {
        // Support instantiation by reflection
    }

    public Edge(String concept1, String concept2, double strength, double truthValue) {
        this.concept1 = concept1;
        this.concept2 = concept2;
        this.strength = strength;
        this.truthValue = truthValue;
    }

    public String getConcept1() {
        return concept1;
    }

    public String getConcept2() {
        return concept2;
    }

    public double getStrength() {
        return strength;
    }
    
    public double getTruthValue() {
        return truthValue;
    }

    public String getOtherConcept(String concept) {
        if (concept.equals(concept1)) {
            return concept2;
        }
        if (concept.equals(concept2)) {
            return concept1;
        }
        throw new IllegalArgumentException(String.format("Concept %s not part of association %s", concept, this));
    }

    public String getNode(Set<String> nodeNames) {
        if (nodeNames.contains(concept1)) {
            return concept1;
        } else if (nodeNames.contains(concept2)) {
            return concept2;
        }

        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Edge)) return false;

        Edge that = (Edge) o;

        if (!concept1.equals(that.concept1)) return false;
        if (!concept2.equals(that.concept2)) return false;

        return true;
    }

    @Override
    public int hashCode() {
        int result = concept1.hashCode();
        result = 31 * result + concept2.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return String.format("%s -%.2f- %s", concept1, truthValue, concept2);
    }
}
