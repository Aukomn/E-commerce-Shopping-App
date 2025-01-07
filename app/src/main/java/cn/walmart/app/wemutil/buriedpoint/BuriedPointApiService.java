package cn.walmart.app.wemutil.buriedpoint;

import java.util.Map;

import cn.walmart.app.wemmodel.Result2;
import io.reactivex.Observable;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * 埋点上报的接口
 */
public interface BuriedPointApiService {

    @POST("monitor-service/buriedPoint/v3/saveBuriedPointList")
    Observable<Result2> saveBuriedPointList(
             @Body Map<String, Object> options
    );

}
