// Sinh kiểu TypeScript từ OpenAPI của backend (G4.02). Backend phải đang chạy.
//   npm run gen:api                                   -> http://localhost:8080
//   STRIDELY_API_URL=http://localhost:18080 npm run gen:api
import { writeFile } from "node:fs/promises";
import openapiTS, { astToString } from "openapi-typescript";

const baseUrl = process.env.STRIDELY_API_URL ?? "http://localhost:8080";
const specUrl = new URL("/v3/api-docs", baseUrl);

const ast = await openapiTS(specUrl);
const header = `// SINH TỰ ĐỘNG bằng \`npm run gen:api\` từ ${specUrl.pathname}. Không sửa tay.\n\n`;
await writeFile(new URL("../src/types/api.d.ts", import.meta.url), header + astToString(ast));
console.log(`Đã sinh src/types/api.d.ts từ ${specUrl}`);
