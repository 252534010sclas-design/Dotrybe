package com.example.dotrybe.model;

public class DrawerMenuItem {
    private String title;
    private int iconRes;
    private boolean isActive;
    private int menuId;

    public DrawerMenuItem(String title, int iconRes, int menuId) {
        this.title = title;
        this.iconRes = iconRes;
        this.menuId = menuId;
        this.isActive = false;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getIconRes() {
        return iconRes;
    }

    public void setIconRes(int iconRes) {
        this.iconRes = iconRes;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public int getMenuId() {
        return menuId;
    }

    public void setMenuId(int menuId) {
        this.menuId = menuId;
    }
}
