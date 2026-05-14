package stubs;

import java.util.ArrayList;
import domain.*;

/**
 * @class ResponseStub
 * @brief Stub implementation of Response for testing purposes.
 */
public class ResponseStub extends Response {
    private Double value;
    private Double normalizedNum;

    public ResponseStub(Double value) {
        this.value = value;
    }

    public ResponseStub(Double value, String u) {
        this.value = value;
        this.username = u;
    }

    @Override
    public Double getNum() { 
        return this.value;
    }

    @Override
    public Double calculateDistance(Response r) {
        ResponseStub other = (ResponseStub) r;
        return Math.abs(this.value - other.value);
    }

    @Override
    public Response createMeanResponse(ArrayList<Response> candidates) {
        Double sum = 0.;
        for (Response r : candidates) {
            sum += ((ResponseStub) r).value;
        }
        return new ResponseStub(sum / candidates.size());
    }

    @Override
    public String toJson() {
        return String.valueOf(value);
    }
    
    @Override
    public String getPrintable() {
        String user = (this.username == null) ? "" : username;
        return user + ": " + String.valueOf(value);
    }

    public Double getValue() {
        return this.value;
    }

    @Override
    public Double getNormalizedNum() {
        return this.normalizedNum;
    }

    @Override
    public void setNormalizedNum(Double max, Double min) {
        if (this.value == null) {
            this.normalizedNum = 0.0;
            return;
        }
        if (max == null || min == null) {
            this.normalizedNum = 0.0;
            return;
        }
        if (max.equals(min)) {
            this.normalizedNum = 0.0;
        } else {
            this.normalizedNum = (this.value - min) / (max - min);
        }
    }
}