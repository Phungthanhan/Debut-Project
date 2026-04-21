import request from "@/shared/services/request";

export const studentService = {
    getStudentProfile() {
    return request.get("/student/profile");
  },
   updateProfile(payload: any) {
    return request.put("/student/profile", payload); 
  },
};