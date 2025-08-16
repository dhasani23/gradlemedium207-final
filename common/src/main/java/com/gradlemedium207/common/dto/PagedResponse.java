package com.gradlemedium207.common.dto;

import java.util.List;

/**
 * Generic paginated response wrapper that includes page metadata.
 * This class provides a standardized format for returning paginated data from API endpoints.
 * It contains metadata about the pagination (total elements, pages, current page, etc.)
 * as well as the actual content items for the current page.
 *
 * @param <T> the type of elements in the content list
 */
public class PagedResponse<T> {

    /**
     * List of data items for the current page
     */
    private List<T> content;
    
    /**
     * Total number of elements across all pages
     */
    private long totalElements;
    
    /**
     * Total number of pages
     */
    private int totalPages;
    
    /**
     * Current page number (0-based)
     */
    private int currentPage;
    
    /**
     * Number of elements per page
     */
    private int pageSize;
    
    /**
     * Indicates if there is a next page
     */
    private boolean hasNext;
    
    /**
     * Indicates if there is a previous page
     */
    private boolean hasPrevious;

    /**
     * Default constructor
     */
    public PagedResponse() {
        // Default constructor
    }

    /**
     * Constructor with all parameters
     * 
     * @param content the list of content items
     * @param totalElements the total number of elements
     * @param totalPages the total number of pages
     * @param currentPage the current page number
     * @param pageSize the page size
     * @param hasNext whether there is a next page
     * @param hasPrevious whether there is a previous page
     */
    public PagedResponse(List<T> content, long totalElements, int totalPages, 
                        int currentPage, int pageSize, boolean hasNext, boolean hasPrevious) {
        this.content = content;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.hasNext = hasNext;
        this.hasPrevious = hasPrevious;
    }

    /**
     * Gets the list of content items
     *
     * @return the content items
     */
    public List<T> getContent() {
        return content;
    }

    /**
     * Sets the list of content items
     *
     * @param content the content items to set
     */
    public void setContent(List<T> content) {
        this.content = content;
    }

    /**
     * Gets the total number of elements
     *
     * @return the total number of elements
     */
    public long getTotalElements() {
        return totalElements;
    }

    /**
     * Sets the total number of elements
     *
     * @param totalElements the total number of elements to set
     */
    public void setTotalElements(long totalElements) {
        this.totalElements = totalElements;
    }

    /**
     * Gets the total number of pages
     *
     * @return the total number of pages
     */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Sets the total number of pages
     *
     * @param totalPages the total number of pages to set
     */
    public void setTotalPages(int totalPages) {
        this.totalPages = totalPages;
    }

    /**
     * Gets the current page number
     *
     * @return the current page number
     */
    public int getCurrentPage() {
        return currentPage;
    }

    /**
     * Sets the current page number
     *
     * @param currentPage the current page number to set
     */
    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    /**
     * Gets the page size
     *
     * @return the page size
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Sets the page size
     *
     * @param pageSize the page size to set
     */
    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    /**
     * Checks if there is a next page
     *
     * @return true if there is a next page, false otherwise
     */
    public boolean isHasNext() {
        return hasNext;
    }

    /**
     * Sets whether there is a next page
     *
     * @param hasNext true if there is a next page, false otherwise
     */
    public void setHasNext(boolean hasNext) {
        this.hasNext = hasNext;
    }

    /**
     * Checks if there is a previous page
     *
     * @return true if there is a previous page, false otherwise
     */
    public boolean isHasPrevious() {
        return hasPrevious;
    }

    /**
     * Sets whether there is a previous page
     *
     * @param hasPrevious true if there is a previous page, false otherwise
     */
    public void setHasPrevious(boolean hasPrevious) {
        this.hasPrevious = hasPrevious;
    }
    
    /**
     * Utility method to create a new PagedResponse from raw pagination data
     * 
     * @param content the list of content items
     * @param totalElements the total number of elements
     * @param pageSize the page size
     * @param currentPage the current page number (0-based)
     * @param <E> the type of elements in the content list
     * @return a new PagedResponse instance
     */
    public static <E> PagedResponse<E> of(List<E> content, long totalElements, int pageSize, int currentPage) {
        int totalPages = pageSize > 0 ? (int) Math.ceil((double) totalElements / (double) pageSize) : 0;
        boolean hasNext = currentPage < totalPages - 1;
        boolean hasPrevious = currentPage > 0;
        
        return new PagedResponse<>(
            content,
            totalElements,
            totalPages,
            currentPage,
            pageSize,
            hasNext,
            hasPrevious
        );
    }
    
    @Override
    public String toString() {
        return "PagedResponse{" +
                "content.size=" + (content != null ? content.size() : 0) +
                ", totalElements=" + totalElements +
                ", totalPages=" + totalPages +
                ", currentPage=" + currentPage +
                ", pageSize=" + pageSize +
                ", hasNext=" + hasNext +
                ", hasPrevious=" + hasPrevious +
                '}';
    }
}