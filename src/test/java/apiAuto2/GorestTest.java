package apiAuto2;

import io.restassured.RestAssured;
import io.restassured.matcher.ResponseAwareMatcher;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.hamcrest.Matcher;
import org.hamcrest.Matchers;
import org.json.JSONObject;
import org.testng.annotations.Test;

import java.io.File;
import java.util.HashMap;
import java.util.Objects;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class GorestTest {
    File file = new File("src/test/resources/user-jsonschema.json");
    String token = "dd2c89e33e14d7327431e48bdca92dbe982bcbd9003593df47bf28246aab1d3f";

    @Test
    public void testGetListUsers() {
        RestAssured.baseURI = "https://gorest.co.in/";
        String token = "dd2c89e33e14d7327431e48bdca92dbe982bcbd9003593df47bf28246aab1d3f";
        given().header("Authorization", "Bearer " + token)
        .when()
                .get("public/v2/users")
        .then().log().all()
                .assertThat().statusCode(200);

    }

    @Test
    public void testGetUser(){
        RestAssured.baseURI = "https://gorest.co.in";

        given()
                .header("Authorization", "Bearer " + token)
        .when().get("/public/v2/users/8336327")
        .then().log().all()
                .assertThat().statusCode(404);
    }

    @Test
    public void testCreateUser(){
        RestAssured.baseURI = "https://gorest.co.in";

        String valueNama = "Shanks";
        String valueEmail = "shanks_" + System.currentTimeMillis() + "@yopmail.com";
        String valueGender = "male";
        String valueStatus = "Active";

        JSONObject bodyObj = new JSONObject();

        bodyObj.put("name", valueNama);
        bodyObj.put("email", valueEmail);
        bodyObj.put("gender", valueGender);
        bodyObj.put("status", valueStatus);

        RestAssured
        .given()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json; charset=utf-8")
                .body(bodyObj.toString())
        .when()
                .post("/public/v2/users")
        .then()
                .log().all()
                .assertThat().statusCode(201)
                .assertThat().body("name", Matchers.equalTo(valueNama))
                .assertThat().body("email", Matchers.equalTo(valueEmail));
    }

    @Test
    public void testGantiDataPut(){
        RestAssured.baseURI = "https://gorest.co.in/";

        //inisialisasi data yang akan diupdate
        int userId = 83394091;
        String newName = "Luffy_" + System.currentTimeMillis();

        // GET data lama
        Response response = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/public/v2/users/" + userId);

        JsonPath jsonPath = response.jsonPath();
        String nameBefore = jsonPath.get("name");
        String email = jsonPath.get("email");
        String gender = jsonPath.get("gender");
        String status = jsonPath.get("status");

        System.out.println("Name before update: " + nameBefore);

        //masukan ke HashMap
        HashMap<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("id", userId);
        bodyMap.put("email", email);
        bodyMap.put("name", newName); //proses di mana nama diganti
        bodyMap.put("gender", gender);
        bodyMap.put("status", status);

        //  konversi Hashmap ke JSONobject
        JSONObject jsonObject = new JSONObject(bodyMap);

        // Eksekusi PUT
        given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json; charset=utf-8")
                .body(jsonObject.toString())
        .when()
                .put("/public/v2/users/" + userId)
        .then().log().all()
                .assertThat().statusCode(404);
//                .assertThat().body("name", equalTo(newName));
    }


    @Test
    public void testGantiDataPatch(){
        RestAssured.baseURI = "https://gorest.co.in/";

        //inisialisasi data yang akan diupdate
        int userId = 8369724;
        String newEmail = "Tester_" + System.currentTimeMillis() + "@yopmail.com";

        // GET data lama
        Response response = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("public/v2/users/" + userId);

        JsonPath jsonPath = response.jsonPath();
        String emailBefore = jsonPath.get("email");

        System.out.println("Name before update " + emailBefore);

        HashMap<String, String> bodyMap = new HashMap<>();
        bodyMap.put("email", newEmail);
        JSONObject jsonObject = new JSONObject(bodyMap);

        given().log().all()
                .header("Authorization", "Bearer " + token)
                .contentType("application/json; charset=utf-8")
                .body(jsonObject.toString())
        .when()
                .patch("/public/v2/users/" + userId)
        .then()
                .log().all()
                .assertThat().statusCode(200)
                .assertThat().body("email", equalTo(newEmail));
    }

    @Test
    public void testDeleteData(){
        RestAssured.baseURI = "https://gorest.co.in/";

        // data to be deleted , negative test
        int userToDelete =  99999999;

        given().when()
                .header("Authorization", "Bearer " + token)
                .delete("public/v2/users/" + userToDelete)
                .then().log().all()
                .assertThat().statusCode(404);
    }
}


















