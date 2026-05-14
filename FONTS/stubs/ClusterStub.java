package stubs;

import domain.Cluster;
import domain.Response;

import java.util.ArrayList;

/**
 * @class ClusterStub
 * @brief Stub implementation of Cluster for testing purposes.
 */
public class ClusterStub extends Cluster {

    private ClusterStub(Builder builder) {
        super(builder);
    }

    @Override
    public void calculate() {
        // Stub implementation: does nothing
    }

    /**
     * @brief Builder for ClusterStub instances.
     */
    public static class Builder extends Cluster.Builder {
        
        @Override
        public Builder responses(ArrayList<ArrayList<Response>> responses) {
            super.responses(responses);
            return this;
        }

        @Override
        public Builder k(int k) {
            super.k(k);
            return this;
        }

        @Override
        public Builder weight(ArrayList<Double> weight) {
            super.weight(weight);
            return this;
        }

        @Override
        public Builder strategyType(int strategyType) {
            super.strategyType(strategyType);
            return this;
        }

        @Override
        public ClusterStub build() {
            return new ClusterStub(this);
        }
    }
}