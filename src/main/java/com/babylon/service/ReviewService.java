package com.babylon.service;

import com.babylon.dao.ReviewDao;
import com.babylon.db.Db;
import com.babylon.model.AwaitingReview;
import com.babylon.model.Book;
import com.babylon.model.Review;
import com.babylon.model.ReviewLine;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Write, edit, and delete reviews for books the member has received. */
public final class ReviewService {

    private final ReviewDao reviews = new ReviewDao();

    public List<Review> forBook(int bookId) throws ServiceException {
        return Connections.query(conn -> reviews.findByBook(conn, bookId));
    }

    public List<Book> booksAwaitingReview(int userId) throws ServiceException {
        return Connections.query(conn -> reviews.findBooksAwaitingReview(conn, userId));
    }

    public List<AwaitingReview> awaiting(int userId) throws ServiceException {
        return Connections.query(conn -> reviews.findAwaitingByUser(conn, userId));
    }

    public List<ReviewLine> writtenBy(int userId) throws ServiceException {
        return Connections.query(conn -> reviews.findLinesByUser(conn, userId));
    }

    public int countFor(int userId) throws ServiceException {
        return Connections.query(conn -> reviews.countByUser(conn, userId));
    }

    public Review write(int userId, int bookId, int rating, String bodyText) throws ServiceException {
        String body = check(rating, bodyText);
        try (Connection conn = Db.getConnection()) {
            if (!reviews.hasDeliveredPurchase(conn, userId, bookId)) {
                throw new ServiceException("You can review a book after it has been delivered.");
            }
            if (reviews.findByUserAndBook(conn, userId, bookId) != null) {
                throw new ServiceException("You have already reviewed this book.");
            }
            Review review = new Review();
            review.setUserId(userId);
            review.setBookId(bookId);
            review.setRating(rating);
            review.setBodyText(body);
            review.setPostDate(LocalDate.now());
            reviews.insert(conn, review);
            return review;
        } catch (SQLException e) {
            throw new ServiceException("The review could not be saved.", e);
        }
    }

    public void edit(int userId, int reviewId, int rating, String bodyText) throws ServiceException {
        String body = check(rating, bodyText);
        try (Connection conn = Db.getConnection()) {
            Review review = reviews.findById(conn, reviewId);
            if (review == null || review.getUserId() != userId) {
                throw new ServiceException("That review does not exist.");
            }
            review.setRating(rating);
            review.setBodyText(body);
            review.setPostDate(LocalDate.now());
            if (reviews.updateForUser(conn, review) != 1) {
                throw new ServiceException("That review does not exist.");
            }
        } catch (SQLException e) {
            throw new ServiceException("The review could not be updated.", e);
        }
    }

    public void delete(int userId, int reviewId) throws ServiceException {
        try (Connection conn = Db.getConnection()) {
            if (reviews.deleteForUser(conn, reviewId, userId) != 1) {
                throw new ServiceException("That review does not exist.");
            }
        } catch (SQLException e) {
            throw new ServiceException("The review could not be deleted.", e);
        }
    }

    private static String check(int rating, String bodyText) throws ServiceException {
        if (rating < 1 || rating > 5) {
            throw new ServiceException("Rating must be from 1 to 5.");
        }
        if (bodyText == null || bodyText.isBlank()) {
            throw new ServiceException("Review text is required.");
        }
        return bodyText.trim();
    }
}
