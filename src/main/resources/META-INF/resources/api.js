const csrfToken = () => document.cookie.match(/(?:^|; )csrf-token=([^;]*)/)?.[1];

const send = async (method, url, body, parse = response => response.json()) => {
  const options = { method, headers: {} };
  if (method !== 'GET') options.headers['X-CSRF-TOKEN'] = csrfToken();
  if (body instanceof FormData) {
    options.body = body;
  } else if (body !== undefined) {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(body);
  }
  const response = await fetch(url, options);
  if (response.ok) {
    return { status: response.status, data: response.status === 204 ? null : await parse(response) };
  }
  if (response.status === 401) throw new Error('Your session has expired. Log in again.');
  const error = await response.json().catch(() => ({}));
  throw Object.assign(new Error(error.message || `Request failed (${response.status})`), { code: error.code });
};

const data = async (method, url, body, parse) => (await send(method, url, body, parse)).data;

const http = {
  send,
  get: (url, params) => data('GET', params ? `${url}?${new URLSearchParams(params)}` : url),
  post: (url, body) => data('POST', url, body),
  put: (url, body) => data('PUT', url, body),
  delete: url => data('DELETE', url),
  upload: (url, formData) => data('POST', url, formData),
  uploadForBlob: (url, formData) => data('POST', url, formData, response => response.blob()),
};

document.addEventListener('alpine:init', () => Alpine.magic('api', () => http));
