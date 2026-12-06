import http from 'k6/http';
import { check, fail, sleep } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const PASSWORD = __ENV.DEMO_USER_PASSWORD;
const TEST = __ENV.TEST || 'smoke';
const LOAD_USERS = 100;
const CHECKOUT_RATIO = 0.3;

const PROFILES = {
    smoke: { vus: 2, duration: '30s' },
    load: {
        stages: [
            { duration: '1m', target: 20 },
            { duration: '3m', target: 20 },
            { duration: '1m', target: 0 },
        ],
    },
    stress: {
        stages: [
            { duration: '1m', target: 25 },
            { duration: '2m', target: 50 },
            { duration: '2m', target: 100 },
            { duration: '2m', target: 100 },
            { duration: '1m', target: 0 },
        ],
    },
    spike: {
        stages: [
            { duration: '10s', target: 5 },
            { duration: '10s', target: 100 },
            { duration: '1m', target: 100 },
            { duration: '10s', target: 5 },
            { duration: '30s', target: 5 },
        ],
    },
};

export const options = {
    ...PROFILES[TEST],
    thresholds: {
        http_req_failed: ['rate<0.01'],
        http_req_duration: ['p(95)<500'],
        checks: ['rate>0.99'],
    },
};

function json(token) {
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers.Authorization = `Bearer ${token}`;
    return { headers };
}

function login(email) {
    const res = http.post(`${BASE_URL}/auth/login`, JSON.stringify({ email, password: PASSWORD }), {
        ...json(),
        tags: { name: 'POST /auth/login' },
    });
    if (!check(res, { 'login 200': (r) => r.status === 200 })) {
        fail(`login ${email} -> ${res.status}`);
    }
    return res.json('accessToken');
}

function pick(list) {
    return list[Math.floor(Math.random() * list.length)];
}

export function setup() {
    if (!PASSWORD) fail('DEMO_USER_PASSWORD is required');
    const token = login('loadtest1@demo.local');
    const res = http.get(`${BASE_URL}/product/search?term=load-product&size=100`, json(token));
    const products = res.json('content') || [];
    if (products.length === 0) fail('No load test products: run k6/seed.sql first');
    return { products: products.map((p) => ({ id: p.id, name: p.name })) };
}

let session;

function getSession() {
    if (!session) {
        const email = `loadtest${((__VU - 1) % LOAD_USERS) + 1}@demo.local`;
        const token = login(email);
        const res = http.get(`${BASE_URL}/address`, { ...json(token), tags: { name: 'GET /address' } });
        session = { token, addressId: res.json('0.id') };
    }
    return session;
}

export default function (data) {
    const { token, addressId } = getSession();
    const auth = json(token);
    const product = pick(data.products);

    let res = http.get(`${BASE_URL}/product/all?page=${Math.floor(Math.random() * 10)}&size=20`,
        { ...auth, tags: { name: 'GET /product/all' } });
    check(res, { 'list 200': (r) => r.status === 200 });

    res = http.get(`${BASE_URL}/product/search?term=${encodeURIComponent(product.name)}`,
        { ...auth, tags: { name: 'GET /product/search' } });
    check(res, { 'search 200': (r) => r.status === 200 });

    res = http.get(`${BASE_URL}/product/${product.id}`, { ...auth, tags: { name: 'GET /product/{id}' } });
    check(res, { 'product 200': (r) => r.status === 200 });
    sleep(Math.random() * 2 + 1);

    res = http.post(`${BASE_URL}/cart/items`,
        JSON.stringify({ productId: product.id, quantity: Math.floor(Math.random() * 3) + 1 }),
        { ...auth, tags: { name: 'POST /cart/items' } });
    check(res, { 'add to cart 201': (r) => r.status === 201 });

    res = http.get(`${BASE_URL}/cart/items`, { ...auth, tags: { name: 'GET /cart/items' } });
    check(res, { 'cart 200': (r) => r.status === 200 });
    sleep(Math.random() * 2 + 1);

    if (Math.random() < CHECKOUT_RATIO) {
        res = http.post(`${BASE_URL}/orders/checkout`, JSON.stringify({ addressId }),
            { ...auth, tags: { name: 'POST /orders/checkout' } });
        if (check(res, { 'checkout 2xx': (r) => r.status >= 200 && r.status < 300 })) {
            res = http.post(`${BASE_URL}/orders/${res.json('id')}/payments`,
                JSON.stringify({ method: 'CARD', cardNumber: '4242424242424242' }),
                { ...auth, tags: { name: 'POST /orders/{id}/payments' } });
            check(res, { 'payment 2xx': (r) => r.status >= 200 && r.status < 300 });
        }
        sleep(1);
    }
}
