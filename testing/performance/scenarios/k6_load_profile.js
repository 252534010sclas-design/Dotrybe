import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = __ENV.PHP_API_BASE_URL || 'http://localhost/dotrybe/api';

export const options = {
  stages: [
    { duration: '15s', target: 5 },
    { duration: '30s', target: 15 },
    { duration: '15s', target: 0 },
  ],
  thresholds: {
    http_req_duration: ['p(95)<500'],
    http_req_failed: ['rate<0.02'],
  },
};

export default function () {
  const res1 = http.get(`${BASE_URL}/get_services.php`);
  check(res1, { 'get_services 200': (r) => r.status === 200 });

  const res2 = http.get(`${BASE_URL}/get_notifications.php`);
  check(res2, { 'get_notifications 200': (r) => r.status === 200 });

  sleep(1);
}
