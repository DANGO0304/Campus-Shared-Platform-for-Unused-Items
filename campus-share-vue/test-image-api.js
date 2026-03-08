const axios = require('axios');

async function testImageApi() {
  try {
    const response = await axios.get('http://localhost:8080/api/v1/items/1');
    console.log('API Response:', response.data);
    console.log('Images:', response.data.images);
    console.log('Main Image:', response.data.mainImage);
  } catch (error) {
    console.error('Error:', error.message);
  }
}

testImageApi();