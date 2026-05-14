package domain;

import java.util.ArrayList;
import java.util.stream.IntStream;


/**
 * @file PCA.java
 * @class PCA
 * @brief The class that is responsible to reduce the dimensions of the ArrayList<ArrayList<Response>> 
 *        to a 2D matrix by using Principal Component Analysis (PCA). 
 * @author Alex Llamas
 */
public class PCA {
    
    /**
     * @brief Original matrix that stores the distance of each response. [Persons][Questions]. 
     */
    private double[][] originalData;  

    /**
     * @brief Data after subtracting the column mean. 
     */
    private double[][] centeredData;  
    
    /**
     * @brief Principal components (eigenvectors) ordered by eigenvalue size.
     */
    private double[][] components;

    /**
     * @brief Mean value per column used to centralize the data. 
     */
    private double[] meanPerColumn;   
    
    /**
     * @brief Number of persons (rows).
     */
    private int nRows;

    /**
     * @brief Number of questions (columns).
     */
    private int nCols;

    /**
     * @brief Index of the question used in the X axis if it has one, -1 otherwise. 
     */
    private int xAxisQuestion; 

    /**
     * @brief Index of the question used in the Y axis if it has one, -1 otherwise.
     */
    private int yAxisQuestion; 

    /**
     * @brief It is true if the first component contains all the variance of the responses. 
     */
    private boolean is1D; 
    
    /**
     * @brief List of rows that has the higher variance for PCA computation. 
     */
    private ArrayList<Integer> selectedRows; 

    /**
     * @brief Eigenvalues associated with the principal components used to compute the variance. 
     */
    private double[] eigenValues; // autovalores para calcular varianza explicada

    /**
     * @brief Constructor of the PCA data structure and computes its transformations. 
     * 
     * 1. Computes the mean response per question. 
     * 2. Actualizes the distance matrix.
     * 3. Centers the data.
     * 4. Performs eigen decompositions 
     * 
     * @param responses Matrix of responses of the cluster
     * @param weight The weight of every question
     */
    public PCA(ArrayList<ArrayList<Response>> responses, ArrayList<Double> weight) {
        if (responses.isEmpty()) throw new AppExceptions.EmptyResponsesException();
        this.nRows = responses.size();
        this.nCols = responses.get(0).size();
        this.xAxisQuestion = -1; 
        this.yAxisQuestion = -1; 
        this.originalData = new double[nRows][nCols];
        this.centeredData = new double[nRows][nCols];
        this.selectedRows = new ArrayList<>();
        for (int i = 0; i < nRows; i++) selectedRows.add(i);
        
        if (nRows < 2) {
            this.eigenValues = new double[nCols];
            if (nCols > 0) this.eigenValues[0] = 1.0;
            this.components = new double[nCols][nCols];
            for(int i=0; i<nCols; i++) this.components[i][i] = 1.0; // Identitys
            this.is1D = true;
            this.xAxisQuestion = 0;
            this.yAxisQuestion = -1;
        }
        else {
            // Computes the mean response per question
            Response[] meanResponses = new Response[nCols];
            for (int j = 0; j < nCols; j++) {
                meanResponses[j] = createMeanResponseForQuestion(responses, j);
            }

            // Computes distance matrix 
            for (int i = 0; i < nRows; i++) {
                ArrayList<Response> personResponses = responses.get(i);
                for (int j = 0; j < nCols; j++) {
                    double d = personResponses.get(j).calculateDistance(meanResponses[j]);
                    originalData[i][j] = d * Math.sqrt(weight.get(j));
                }
            }

            buildCenteredMatrix();
            computePCA();
        }
    }

    /**
     * @brief Selects a subset of rows for PCA.
     * @param rows List of row indexes to include in PCA.
     */
    public void selectRows(ArrayList<Integer> rows) {
        this.selectedRows = new ArrayList<>(rows);
    }

    /**
     * @brief Centers the matrix by subtracting the mean per column.
     */
    private void buildCenteredMatrix() {
        centeredData = new double[selectedRows.size()][nCols];
        meanPerColumn = new double[nCols];

        // Computes the means 
        for (int j = 0; j < nCols; j++) {
            double sum = 0.0;
            for (int i : selectedRows) sum += originalData[i][j];
            meanPerColumn[j] = sum / selectedRows.size();
        }

        // Substracts the means
        for (int r = 0; r < selectedRows.size(); r++) {
            int i = selectedRows.get(r);
            for (int j = 0; j < nCols; j++) {
                centeredData[r][j] = originalData[i][j] - meanPerColumn[j];
            }
        }
    }

    /**
     * @brief Perfoms the PCA
     * 
     * It computes the covariance matrix, uses the Jacobi method to do the Eigen Decomposition and 
     * sorts eigenvalues and eigenvectors 
     */
    private void computePCA() {
        int n = centeredData.length;
        int m = centeredData[0].length;

        // Covariance
        double[][] cov = new double[m][m];
        for (int i = 0; i < m; i++) {
            for (int j = i; j < m; j++) {
                double sum = 0.0;
                for (int k = 0; k < n; k++) sum += centeredData[k][i] * centeredData[k][j];
                cov[i][j] = sum / (n - 1);
                cov[j][i] = cov[i][j];
            }
        }

        EigenDecomposition eigen = new EigenDecomposition(cov);

        // Sort from larges to smallest eigenvalue
        double[] unsortedValues = eigen.getEigenValues();
        double[][] unsortedVectors = eigen.getEigenVectors();
        Integer[] indices = IntStream.range(0, unsortedValues.length).boxed().toArray(Integer[]::new);
        java.util.Arrays.sort(indices, (a, b) -> Double.compare(unsortedValues[b], unsortedValues[a]));

        components = new double[m][m];
        eigenValues = new double[m];
        for (int i = 0; i < m; i++) {
            int idx = indices[i];
            eigenValues[i] = unsortedValues[idx];
            for (int j = 0; j < m; j++) {
                components[j][i] = unsortedVectors[j][idx];
            }
        }
        xAxisQuestion = indices[0]; 

        double totalEigen = 0.0;
        for (double val : eigenValues) totalEigen += val;
        is1D = totalEigen > 0 && (eigenValues[0] / totalEigen >= 0.9999);

        yAxisQuestion = is1D ? -1 : indices[1];
    }

    /**
     * @brief Projects the centered data into the 2 principal components (2D).
     * 
     * @return Matrix of size [people][2] with transformed coordinates. 
     */
    public double[][] transform2D() {
        int n = centeredData.length;
        double[][] projected = new double[n][2];

        for (int i = 0; i < n; i++) {
            for (int d = 0; d < Math.min(2,n); d++) {
                double sum = 0.0;
                for (int j = 0; j < nCols; j++) sum += centeredData[i][j] * components[j][d];
                projected[i][d] = sum;
            }
        }
        return projected;
    }

    /**
     * @brief Computes the variance of the first 2 components. 
     * 
     * @return Variance in range [0..1].
     */
    public double getVarianceExplained2D() {
        if (nRows <= 1) return 1.0;
        double total = 0;
        for (double val : eigenValues) total += val;
        if (total == 0) return 0.0;
        return (eigenValues[0] + eigenValues[1]) / total;
    }
    /**
     * @brief Returns true if the first component contains all the variance
     * @return True if the first component contains all the variance. Otherwise, false.
     */
    public boolean getIs1D() {
        return is1D; 
    }
    /**
     * @brief Get the corresponding index of the question used in the X axis. 
     * @return The index corresponding to the question if it has one, -1 otherwise.
     */
    public int getXQuestion() { 
        return this.xAxisQuestion;     
    }
    
    /**
     * @brief Get the corresponding index of the question used in the X axis.
     * @return The index corresponding to the question if it has one, -1 otherwise. 
     */
    public int getYQuestion() { 
        return this.yAxisQuestion; 
     }

    /**
     * @brief Builds the representative response for each question used in the distance calculation. 
     * @param responses Matrix of the original responses
     * @param q Questions (index of the column)
     * @return Mean Response object
     */
    private Response createMeanResponseForQuestion(ArrayList<ArrayList<Response>> responses, int q) {
            
        ArrayList<Response> candidates = new ArrayList<>();
        for (ArrayList<Response> r : responses) candidates.add(r.get(q));
        return candidates.get(0).createMeanResponse(candidates);
    }



    // ===========
    // Auxiliar class used for the eigenvalues and eigenvectors to not make uses of a library
    // ===========
    
    /**
     * @brief Auxiliar helper class implementing Jacobi eigenvalue decomposition
     * @class EigenDecomposition
     * It is mainly used to not use any library that already does the PCA
     * @author Alex Llamas
     */
    private static class EigenDecomposition {
        private double[][] vectors;
        private double[] values;

        /**
         * @brief Computes eigenvalues and eigenvectors using Jacobi method. 
         * @param cov Symmetric covariance matrix.  
         */
        public EigenDecomposition(double[][] cov) {
            int n = cov.length;
            vectors = new double[n][n];
            values = new double[n];
            JacobiEigen(cov);
        }

        /**
         * @brief Get the eigenvalues of the eigenDecomposition
         * @return Array of eigenvalues
         */
        public double[] getEigenValues() { return values; }

        /**
         * @brief Get the matrix of eigenvectors of the eigenDecomposition
         * @return Matrix of eigenvectors
         */
        public double[][] getEigenVectors() { return vectors; }

        /**
         * Jacobi eigenvalue algorithm for symmetric matrix.
         * @param a Symmetric matrix. 
         */
        private void JacobiEigen(double[][] a) {
            int n = a.length;
            double[][] v = new double[n][n];
            for (int i = 0; i < n; i++) v[i][i] = 1.0;

            double[][] A = new double[n][n];
            for (int i = 0; i < n; i++) System.arraycopy(a[i], 0, A[i], 0, n);

            int maxIter = 100;
            for (int iter = 0; iter < maxIter; iter++) {
                // Find max off-diagonal
                double max = 0;
                int p = 0, q = 0;
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        if (Math.abs(A[i][j]) > max) { max = Math.abs(A[i][j]); p = i; q = j; }
                    }
                }
                if (max < 1e-10) break;

                double theta = 0.5 * Math.atan2(2 * A[p][q], A[q][q] - A[p][p]);
                double c = Math.cos(theta);
                double s = Math.sin(theta);

                double app = c*c*A[p][p] - 2*s*c*A[p][q] + s*s*A[q][q];
                double aqq = s*s*A[p][p] + 2*s*c*A[p][q] + c*c*A[q][q];
                A[p][p] = app; A[q][q] = aqq; A[p][q] = 0; A[q][p] = 0;

                for (int i = 0; i < n; i++) if (i != p && i != q) {
                    double aip = c*A[i][p] - s*A[i][q];
                    double aiq = s*A[i][p] + c*A[i][q];
                    A[i][p] = aip; A[p][i] = aip; A[i][q] = aiq; A[q][i] = aiq;
                }

                for (int i = 0; i < n; i++) {
                    double vip = c*v[i][p] - s*v[i][q];
                    double viq = s*v[i][p] + c*v[i][q];
                    v[i][p] = vip; v[i][q] = viq;
                }
            }

            for (int i = 0; i < n; i++) values[i] = A[i][i];
            vectors = v;
        }
    }
}
