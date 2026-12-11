import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  ext: {
    loadimpact: {
      projectID: 8514263,
      name: 'BPcafermin Smoke Test',
    },
  },
  stages: [
    { duration: '1m', target: 20 },
    { duration: '1m', target: 20 },
    { duration: '1m', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<300'],
  },
};

export default function () {
  const response = http.get(`${__ENV.BASE_URL || 'https://bpcafermin-staging-awffb2ayhka8f9a9.denmarkeast-01.azurewebsites.net'}/`);

  check(response, {
    'status is 200': (r) => r.status === 200,
    'page contains calculator': (r) => r.body.includes('BP Category Calculator'),
  });

  sleep(3);
}
