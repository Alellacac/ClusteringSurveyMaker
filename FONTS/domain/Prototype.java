package domain;

import java.util.ArrayList;

/**
 * @file Prototype.java
 * @class Prototype
 * @brief Lightweight container representing a cluster prototype and its
 *        members.
 *
 *        Prototype encapsulates a centroid (which can be a real responder or a
 *        synthetic
 *        mean responder) and the collection of responders assigned to that
 *        centroid.
 *        Used by clustering algorithms to represent cluster state and perform
 *        evaluations.
 * @author Victor Ariño, Roc Codina
 */
public class Prototype {
    /**
     * Centroid of the cluster: a ArrayList<Response> representing the prototype
     * answers.
     */
    private ArrayList<Response> centroid;

    /**
     * Responders assigned to this prototype. Each element is a ArrayList<Response>.
     */
    private ArrayList<ArrayList<Response>> responders;

    /**
     * Constructor of Prototype.
     * 
     * @param centroid
     * @param responders
     */
    public Prototype(ArrayList<Response> centroid,
            ArrayList<ArrayList<Response>> responders) {
        this.centroid = centroid;
        this.responders = responders;
    }

    /**
     * @brief Retrieve the centroid for this prototype.
     * @return ArrayList<Response> representing the centroid answers.
     */
    public ArrayList<Response> getCentroid() {
        return centroid;
    }

    /**
     * @brief Retrieve the responders assigned to this prototype.
     * @return ArrayList of responders (each responder is a ArrayList<Response>).
     */
    public ArrayList<ArrayList<Response>> getResponders() {
        return responders;
    }

    /**
     * @brief Convert the prototype information to a JSON string representation
     * 
     *        Serializes the prototype data including the complete centroid (with all
     *        response details) and a list of responder usernames. The centroid includes
     *        full response information (type, values, normalized values) while responders
     *        are represented by their usernames. only
     * 
     * @return JSON string
     */
    public String toJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\"centroid\":[");
        
        for (int i = 0; i < centroid.size(); i++) {
            json.append(centroid.get(i).toJson());
            if (i < centroid.size() - 1) json.append(",");
        }
        
        json.append("],\"responders\":[");
        for (int i = 0; i < responders.size(); i++) {
            ArrayList<Response> responder = responders.get(i);
            json.append("{\"username\":\"").append(responder.get(0).getUsername()).append("\"}");
            if (i < responders.size() - 1) json.append(",");
        }
        
        json.append("]}");
        return json.toString();
    }
}
