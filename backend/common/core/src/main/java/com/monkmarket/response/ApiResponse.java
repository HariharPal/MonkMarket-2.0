package com.monkmarket.response;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private int status;
    private String message;
    private T data;
    private String timestamp;
    private Object metadata;

    public static <T> ApiResponseBuilder<T> builder(){
        return new ApiResponseBuilder<>();
    }

    public static class ApiResponseBuilder<T>{
        private boolean success;
        private int status;
        private String message;
        private T data;
        private String timestamp;
        private Object metadata;

        public ApiResponseBuilder<T> success(boolean success){
            this.success = success;
            return this;
        }
        public ApiResponseBuilder<T> status(int status){
            this.status = status;
            return this;
        }
        public ApiResponseBuilder<T> message(String message){
            this.message = message;
            return this;
        }
        public ApiResponseBuilder<T> data(T data){
            this.data = data;
            return this;
        }
        public ApiResponseBuilder<T> timestamp(String timestamp){
            this.timestamp = timestamp;
            return this;
        }
        public ApiResponseBuilder<T> metadata(Object metadata){
            this.metadata = metadata;
            return this;
        }

        public ApiResponse<T> build() {
            ApiResponse<T> response = new ApiResponse<>();
            response.success = this.success;
            response.status = this.status;
            response.message = this.message;
            response.data = this.data;
            response.timestamp = this.timestamp;
            response.metadata = this.metadata;
            return response;
        }

    }

}
