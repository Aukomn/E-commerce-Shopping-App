package cn.walmart.app.wemorder.order.comment.bean;

import java.util.List;

public class CommitCommentGoodsBean {


    public InputJsonBean inputJson;

    public static class InputJsonBean {
        public List<AddCommentGoodsBean> userAddMPCommentVOList;

        public List<AddCommentGoodsBean> getUserAddMPCommentVOList() {
            return userAddMPCommentVOList;
        }

        public void setUserAddMPCommentVOList(List<AddCommentGoodsBean> userAddMPCommentVOList) {
            this.userAddMPCommentVOList = userAddMPCommentVOList;
        }
    }
}
