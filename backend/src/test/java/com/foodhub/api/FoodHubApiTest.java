package com.foodhub.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
class FoodHubApiTest {
 @Autowired MockMvc mvc;
 @Test void customerCanRegisterAndLoginAndTokenCanReadMe() throws Exception {
  String body="{\"email\":\"audit-customer@example.test\",\"password\":\"correct-horse-42\",\"fullName\":\"Audit Customer\",\"role\":\"CUSTOMER\"}";
  String response=mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.token").isNotEmpty()).andExpect(jsonPath("$.user.role").value("CUSTOMER")).andReturn().getResponse().getContentAsString();
  String token=com.jayway.jsonpath.JsonPath.read(response,"$.token");
  mvc.perform(get("/api/v1/auth/me").header("Authorization","Bearer "+token)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("audit-customer@example.test"));
 }
 @Test void adminCannotSelfRegisterAndCustomerCannotEnterAdminRoute() throws Exception {
  String admin="{\"email\":\"bad-admin@example.test\",\"password\":\"correct-horse-42\",\"fullName\":\"Bad Admin\",\"role\":\"ADMIN\"}";
  mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(admin)).andExpect(status().isForbidden());
  String login="{\"email\":\"customer@foodhub.local\",\"password\":\"test-only-password\"}";
  String response=mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(login)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
  String token=com.jayway.jsonpath.JsonPath.read(response,"$.token");
  mvc.perform(get("/api/v1/admin/users").header("Authorization","Bearer "+token)).andExpect(status().isForbidden());
 }
 @Test void restaurantListingReturnsPageMetadataAndRejectsUnauthenticatedProtectedRoute() throws Exception {
  mvc.perform(get("/api/v1/restaurants?page=0&size=2&sort=name,asc")).andExpect(status().isOk()).andExpect(jsonPath("$.content").isArray()).andExpect(jsonPath("$.number").value(0)).andExpect(jsonPath("$.size").value(2)).andExpect(jsonPath("$.totalElements").exists());
  mvc.perform(get("/api/v1/orders")).andExpect(status().isUnauthorized());
 }
 @Test void completeCustomerOwnerDeliveryReviewAndAdminFlow() throws Exception {
  String reg="{\"email\":\"journey@example.test\",\"password\":\"journey-password-44\",\"fullName\":\"Journey Customer\",\"role\":\"CUSTOMER\"}";
  String customerToken=com.jayway.jsonpath.JsonPath.read(mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(reg)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(),"$.token");
  String listing=mvc.perform(get("/api/v1/restaurants?q=Copper&page=0&size=5&sort=name,asc")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();long restaurantId=((Number)com.jayway.jsonpath.JsonPath.read(listing,"$.content[0].id")).longValue();
  mvc.perform(get("/api/v1/restaurants?vegetarian=true&page=0&size=10")).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(4));
  String menu=mvc.perform(get("/api/v1/restaurants/"+restaurantId+"/menu?vegetarian=true&page=0&size=5&sort=priceCents,asc")).andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(2)).andReturn().getResponse().getContentAsString();long menuId=((Number)com.jayway.jsonpath.JsonPath.read(menu,"$.content[0].id")).longValue();
  String orderBody="{\"restaurantId\":"+restaurantId+",\"deliveryAddress\":\"12 Audit Lane, Test City\",\"items\":[{\"menuItemId\":"+menuId+",\"quantity\":2}]}";
  String order=mvc.perform(post("/api/v1/orders").header("Authorization","Bearer "+customerToken).contentType(MediaType.APPLICATION_JSON).content(orderBody)).andExpect(status().isOk()).andExpect(jsonPath("$.totalCents").isNumber()).andReturn().getResponse().getContentAsString();long orderId=((Number)com.jayway.jsonpath.JsonPath.read(order,"$.id")).longValue();
  mvc.perform(post("/api/v1/payments/mock").header("Authorization","Bearer "+customerToken).contentType(MediaType.APPLICATION_JSON).content("{\"orderId\":"+orderId+"}")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));
  String ownerToken=login("owner@foodhub.local","test-only-password");
  mvc.perform(patch("/api/v1/owner/orders/"+orderId).header("Authorization","Bearer "+ownerToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"READY_FOR_PICKUP\"}")).andExpect(status().isConflict());
  mvc.perform(patch("/api/v1/owner/orders/"+orderId).header("Authorization","Bearer "+ownerToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"CONFIRMED\"}")).andExpect(status().isOk());
  mvc.perform(patch("/api/v1/owner/orders/"+orderId).header("Authorization","Bearer "+ownerToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"PREPARING\"}")).andExpect(status().isOk());
  mvc.perform(patch("/api/v1/owner/orders/"+orderId).header("Authorization","Bearer "+ownerToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"READY_FOR_PICKUP\"}")).andExpect(status().isOk());
  String deliveryToken=login("delivery@foodhub.local","test-only-password");String assignments=mvc.perform(get("/api/v1/delivery/assignments").header("Authorization","Bearer "+deliveryToken)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();long assignmentId=((Number)com.jayway.jsonpath.JsonPath.read(assignments,"$.content[0].id")).longValue();
  mvc.perform(patch("/api/v1/delivery/assignments/"+assignmentId).header("Authorization","Bearer "+deliveryToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"OUT_FOR_DELIVERY\"}")).andExpect(status().isOk());
  mvc.perform(patch("/api/v1/delivery/assignments/"+assignmentId).header("Authorization","Bearer "+deliveryToken).contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DELIVERED\"}")).andExpect(status().isOk());
  mvc.perform(get("/api/v1/orders/"+orderId).header("Authorization","Bearer "+customerToken)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DELIVERED"));
  mvc.perform(post("/api/v1/reviews").header("Authorization","Bearer "+customerToken).contentType(MediaType.APPLICATION_JSON).content("{\"orderId\":"+orderId+",\"restaurantId\":"+restaurantId+",\"rating\":5,\"comment\":\"Excellent test meal\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(5));
  String adminToken=login("admin@foodhub.local","test-only-password");
  mvc.perform(get("/api/v1/admin/users?page=0&size=10").header("Authorization","Bearer "+adminToken)).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").isNumber());
  mvc.perform(get("/api/v1/admin/restaurants?page=0&size=10").header("Authorization","Bearer "+adminToken)).andExpect(status().isOk());
  mvc.perform(get("/api/v1/admin/orders?page=0&size=10").header("Authorization","Bearer "+adminToken)).andExpect(status().isOk()).andExpect(jsonPath("$.content[0].id").value((int)orderId));
 }
 private String login(String email,String password)throws Exception{String b="{\"email\":\""+email+"\",\"password\":\""+password+"\"}";String r=mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content(b)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();return com.jayway.jsonpath.JsonPath.read(r,"$.token");}
}
