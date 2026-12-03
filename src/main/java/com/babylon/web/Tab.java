package com.babylon.web;

/** One filter pill with its count: a genre on the shelf or a status on the orders page. */
public final class Tab {

    private final String label;
    private final String value;
    private final int count;
    private final boolean selected;

    Tab(String label, String value, int count, boolean selected) {
        this.label = label;
        this.value = value;
        this.count = count;
        this.selected = selected;
    }

    public String getLabel() {
        return label;
    }

    /** The request parameter value. Blank means no filter. */
    public String getValue() {
        return value;
    }

    public int getCount() {
        return count;
    }

    public boolean isSelected() {
        return selected;
    }
}
