package cn.walmart.app.detail.entity;

public class CommentShine{

	private long mpCommentId;
	private String videoUrl;
	private Object videoCover;
	private String pic;

	public void setMpCommentId(long mpCommentId){
		this.mpCommentId = mpCommentId;
	}

	public long getMpCommentId(){
		return mpCommentId;
	}

	public void setVideoUrl(String videoUrl){
		this.videoUrl = videoUrl;
	}

	public String getVideoUrl(){
		return videoUrl;
	}

	public void setVideoCover(Object videoCover){
		this.videoCover = videoCover;
	}

	public Object getVideoCover(){
		return videoCover;
	}

	public void setPic(String pic){
		this.pic = pic;
	}

	public String getPic(){
		return pic;
	}
}
