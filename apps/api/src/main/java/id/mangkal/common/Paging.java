package id.mangkal.common;

public final class Paging {

    private static final int DEFAULT_SIZE = 20;

    private Paging() {}

    public static int page(PageQuery query) {
        Integer page = query.page();
        return page == null ? 0 : page;
    }

    public static int size(PageQuery query) {
        Integer size = query.size();
        return size == null ? DEFAULT_SIZE : size;
    }

    public static int offset(PageQuery query) {
        return page(query) * size(query);
    }
}
