package edu.nuc.powerimsback.vo;

public class MenuAuthVO {

    private String title;
    private String authMark;

    public MenuAuthVO() {
    }

    public MenuAuthVO(String title, String authMark) {
        this.title = title;
        this.authMark = authMark;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthMark() { return authMark; }
    public void setAuthMark(String authMark) { this.authMark = authMark; }
}
