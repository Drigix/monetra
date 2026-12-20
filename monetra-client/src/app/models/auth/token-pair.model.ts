export class TokenResponse {
    constructor(
        public tokenType: string,
        public accessToken: string,
        public accessTokenExpiresAt: string,
        public refreshToken: string,
        public refreshTokenExpiresAt: string
    ) { }
}