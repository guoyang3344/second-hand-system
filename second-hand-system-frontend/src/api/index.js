// API请求模块

const API_BASE_URL = '/api';

// 通用请求方法
async function request(url, options = {}) {
  const response = await fetch(`${API_BASE_URL}${url}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options.headers
    }
  });
  
  const data = await response.json();
  return data;
}

// 用户相关API
export const userAPI = {
  login: async (username, password) => {
    return request('/user/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    });
  },
  register: async (userData) => {
    return request('/user/register', {
      method: 'POST',
      body: JSON.stringify(userData)
    });
  }
};

// 商品相关API
export const productAPI = {
  getList: async () => {
    return request('/product/list');
  },
  getDetail: async (id) => {
    return request(`/product/detail/${id}`);
  },
  add: async (productData) => {
    return request('/product/add', {
      method: 'POST',
      body: JSON.stringify(productData)
    });
  },
  update: async (productData) => {
    return request('/product/update', {
      method: 'PUT',
      body: JSON.stringify(productData)
    });
  },
  delete: async (id) => {
    return request(`/product/delete/${id}`, {
      method: 'DELETE'
    });
  }
};

// 订单相关API
export const orderAPI = {
  create: async (orderData) => {
    return request('/order/create', {
      method: 'POST',
      body: JSON.stringify(orderData)
    });
  },
  getList: async (userId) => {
    return request(`/order/list/${userId}`);
  },
  getDetail: async (id) => {
    return request(`/order/detail/${id}`);
  },
  updateStatus: async (id, status) => {
    return request('/order/updateStatus', {
      method: 'PUT',
      body: JSON.stringify({ id, status })
    });
  }
};
