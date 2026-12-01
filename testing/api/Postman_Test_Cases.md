\# QualityGuard – Postman API Test Suite



Base URL: http://localhost:8080



\## 1. Health API



Method: GET



Endpoint:

`{{baseUrl}}/api/health`



Expected: HTTP 200



Tests:

```javascript

pm.test("Status code is 200", function () {

&#x20;   pm.response.to.have.status(200);

});



pm.test("Application is running", function () {

&#x20;   const response = pm.response.json();

&#x20;   pm.expect(response.status).to.eql("running");

});

```



\## 2. User Registration



Method: POST



Endpoint:

`{{baseUrl}}/api/auth/register`



Body:

```json

{

&#x20;   "name": "QA Tester",

&#x20;   "email": "qa.tester@example.com",

&#x20;   "password": "TestPass123"

}

```



Expected: HTTP 201



Tests:

```javascript

pm.test("Registration successful", function () {

&#x20;   pm.response.to.have.status(201);

});



pm.test("User ID is returned", function () {

&#x20;   pm.expect(pm.response.json()).to.have.property("userId");

});

```



\## 3. User Login



Method: POST



Endpoint:

`{{baseUrl}}/api/auth/login`



Body:

```json

{

&#x20;   "email": "qa.tester@example.com",

&#x20;   "password": "TestPass123"

}

```



Expected: HTTP 200



\## 4. Product Listing



Method: GET



Endpoint:

`{{baseUrl}}/api/products`



Expected: HTTP 200



Tests:

```javascript

pm.test("Products endpoint returns 200", function () {

&#x20;   pm.response.to.have.status(200);

});



pm.test("Response is an array", function () {

&#x20;   pm.expect(pm.response.json()).to.be.an("array");

});

```



\## 5. Product Search



Method: GET



Endpoint:

`{{baseUrl}}/api/products/search?keyword=Laptop`



Expected: HTTP 200



\## 6. Add Product



Method: POST



Endpoint:

`{{baseUrl}}/api/products`



Body:

```json

{

&#x20;   "name": "Laptop",

&#x20;   "description": "QA testing laptop",

&#x20;   "price": 55000,

&#x20;   "stock": 10,

&#x20;   "category": "Electronics"

}

```



Expected: HTTP 201



\## 7. Add Cart Item



Method: POST



Endpoint:

`{{baseUrl}}/api/cart/add`



Body:

```json

{

&#x20;   "userId": 1,

&#x20;   "productId": 1,

&#x20;   "quantity": 2

}

```



Expected: HTTP 201



\## 8. View Cart



Method: GET



Endpoint:

`{{baseUrl}}/api/cart/1`



Expected: HTTP 200



\## 9. Checkout



Method: POST



Endpoint:

`{{baseUrl}}/api/orders/checkout/1`



Expected: HTTP 200



\## 10. Order History



Method: GET



Endpoint:

`{{baseUrl}}/api/orders/1`



Expected: HTTP 200



\## Negative Test Scenarios



| ID | Scenario | Expected Status |

|---|---|---|

| API-NEG-001 | Register duplicate email | 409 |

| API-NEG-002 | Register invalid email | 400 |

| API-NEG-003 | Login with incorrect password | 401 |

| API-NEG-004 | Add product with negative stock | 400 |

| API-NEG-005 | Add cart quantity 0 | 400 |

| API-NEG-006 | Checkout empty cart | 400 |



