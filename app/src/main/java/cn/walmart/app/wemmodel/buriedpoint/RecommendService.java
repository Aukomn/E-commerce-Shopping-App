package cn.walmart.app.wemmodel.buriedpoint;

public class RecommendService {
    private String request_id;
    private String trace_id;
    private String alg_id;

    public void setRequest_id(String request_id) {
        this.request_id = request_id;
    }

    public void setTrace_id(String trace_id) {
        this.trace_id = trace_id;
    }

    public void setAlg_id(String alg_id) {
        this.alg_id = alg_id;
    }

    public String getRequest_id() {
        return request_id;
    }

    public String getTrace_id() {
        return trace_id;
    }

    public String getAlg_id() {
        return alg_id;
    }
}
