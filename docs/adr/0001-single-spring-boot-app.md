# One Spring Boot application, not microservices

The backend is a single Spring Boot application in `backend/`, organized internally by feature (post, category, tag, auth). A one-Author blog has no real service boundaries, and splitting it would add network calls, separate deploys and cross-service data ownership with nothing to gain. If a real independent service is needed later (for example, image processing), it goes in its own subfolder under `backend/` or `frontend/`.
