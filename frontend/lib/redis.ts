import { Redis } from '@upstash/redis';

let redisClient: Redis | undefined;

export function getRedisClient(): Redis {
  const url = process.env.UPSTASH_REDIS_REST_URL?.trim();
  const token = process.env.UPSTASH_REDIS_REST_TOKEN?.trim();

  if (!url || !token) {
    throw new Error(
      'UPSTASH_REDIS_REST_URL and UPSTASH_REDIS_REST_TOKEN must be configured.'
    );
  }

  if (!redisClient) {
    redisClient = Redis.fromEnv();
  }

  return redisClient;
}
