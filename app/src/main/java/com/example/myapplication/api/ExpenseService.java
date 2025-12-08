package com.example.myapplication.api;

import com.example.myapplication.models.ExpenseData;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ExpenseService {
    @GET("expenses")
    Call<List<ExpenseData>> getExpenses(@Header("X-DB-NAME") String dbName);

    @POST("expenses")
    Call<ExpenseData> addExpense(
            @Header("X-DB-NAME") String dbName,
            @Body ExpenseData expense
    );

    @PUT("expenses/{id}")
    Call<ExpenseData> updateExpense(
            @Header("X-DB-NAME") String dbName,
            @Path("id") String id,
            @Body ExpenseData expense
    );

    @DELETE("expenses/{id}")
    Call<Void> deleteExpense(
            @Header("X-DB-NAME") String dbName,
            @Path("id") String id
    );
}