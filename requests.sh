#!/bin/bash
# Run while the app is running. Each call prints the status code and body.
H='Content-Type: application/json'
U=http://localhost:8080/api
req() { echo; echo "## $1 $2 (expect $3)"; curl -s -w '\nHTTP %{http_code}\n' -X $1 "$U$2" -H "$H" ${4:+-d "$4"}; }

ASHA='{"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","tags":["java"]}'
echo "## create profile (expect 201)"
OUT=$(curl -s -w '\n%{http_code}' -X POST $U/profiles -H "$H" -d "$ASHA"); echo "$OUT"
PID=$(echo "$OUT" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)
[ -z "$PID" ] && { echo "Profile not created. If it already exists, reset the database."; exit 1; }

echo; echo "## create listing (expect 201)"
OUT=$(curl -s -w '\n%{http_code}' -X POST $U/listings -H "$H" -d "{\"title\":\"Java collections practice\",\"description\":\"Beginner exercises on lists and maps\",\"tags\":[\"collections\"],\"tutorId\":$PID}"); echo "$OUT"
LID=$(echo "$OUT" | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

req GET /profiles 200
req GET /profiles/$PID 200
req GET "/profiles/search?tag=JAVA" 200
req GET /listings 200
req GET /listings/$LID 200
req GET "/listings/search?tag=Collections" 200
req GET "/listings/search?tag=nothing" 200
req GET /listings/by-owner/$PID 200
req PATCH /profiles/$PID 200 '{"bio":"Teaches core Java"}'
req PATCH /profiles/$PID 200 '{"bio":null}'
req PUT /profiles/$PID 200 "$ASHA"
req PATCH /listings/$LID 200 '{"title":"Java collections drills"}'
req PUT /listings/$LID 200 "{\"title\":\"Java collections practice\",\"description\":\"Beginner exercises on lists and maps\",\"tags\":[\"collections\"],\"tutorId\":$PID}"
req POST /profiles 409 "$ASHA"
req POST /profiles 400 '{"name":"","email":"bad","bio":"x","tags":[]}'
req GET /profiles/999999 404
req GET /listings/by-owner/999999 404
