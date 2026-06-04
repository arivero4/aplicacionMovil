package com.example.proyecto.data.remote;

import com.example.proyecto.model.AuthResponse;
import com.example.proyecto.model.Course;
import com.example.proyecto.model.LoginRequest;
import com.example.proyecto.model.Module;
import com.example.proyecto.model.Quiz;
import com.example.proyecto.model.QuizResult;
import com.example.proyecto.model.RegisterRequest;

import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Streaming;

public interface ApiService {
    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest loginRequest);

    @POST("auth/register")
    Call<ResponseBody> register(@Body RegisterRequest registerRequest);

    @GET("courses")
    Call<List<Course>> getCourses();

    @GET("courses")
    Call<List<Course>> getCoursesPaginated(@Query("page") int page, @Query("limit") int limit);

    @GET("courses/search")
    Call<List<Course>> searchCourses(@Query("query") String query);

    @GET("courses/search")
    Call<List<Course>> searchCoursesPaginated(@Query("query") String query, @Query("page") int page, @Query("limit") int limit);

    @GET("courses/filter")
    Call<List<Course>> filterCourses(@Query("category") String category, @Query("difficulty") String difficulty);

    @POST("courses")
    Call<Course> createCourse(@Body Course course);

    @GET("courses/{id}/modules")
    Call<List<Module>> getCourseModules(@Path("id") Long courseId);

    @GET("modules/{id}/quiz")
    Call<Quiz> getQuizByModule(@Path("id") Long moduleId);

    @POST("quizzes/{id}/submit")
    Call<Map<String, Object>> submitQuiz(@Path("id") Long quizId, @Body Map<Long, Long> answers);

    @Streaming
    @GET("courses/{id}/certificate")
    Call<ResponseBody> downloadCertificate(@Path("id") Long courseId);

    @GET("user/profile")
    Call<Map<String, String>> getUserProfile();

    @GET("user/quiz-history")
    Call<List<QuizResult>> getQuizHistory();

    @POST("user/favorites/{courseId}")
    Call<ResponseBody> addToFavorites(@Path("courseId") Long courseId);

    @GET("user/favorites")
    Call<List<Course>> getFavorites();

    @POST("user/favorites/{courseId}/remove")
    Call<ResponseBody> removeFromFavorites(@Path("courseId") Long courseId);

    @GET("lessons/{id}/media")
    Call<List<com.example.proyecto.model.MediaContent>> getLessonMedia(@Path("id") Long lessonId);

    @GET("lessons/{id}/comments")
    Call<List<com.example.proyecto.model.Comment>> getComments(@Path("id") Long lessonId);

    @POST("lessons/{id}/comments")
    Call<com.example.proyecto.model.Comment> addComment(@Path("id") Long lessonId, @Body com.example.proyecto.model.Comment comment);

    @POST("comments/{id}/like")
    Call<ResponseBody> likeComment(@Path("id") Long commentId);

    @GET("courses/{id}/grades")
    Call<com.example.proyecto.model.GradeDetail> getCourseGrades(@Path("id") Long courseId);

    @GET("user/recommendations")
    Call<List<com.example.proyecto.model.CourseRecommendation>> getRecommendedCourses();

    @GET("courses/{id}/certificate")
    Call<com.example.proyecto.model.Certificate> getCertificate(@Path("id") Long courseId);

    @POST("courses/{id}/certificate/share")
    Call<com.example.proyecto.model.Certificate> generateShareableLink(@Path("id") Long courseId);
}
