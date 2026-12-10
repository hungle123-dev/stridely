import { defineConfig, globalIgnores } from "eslint/config";
import nextVitals from "eslint-config-next/core-web-vitals";
import nextTs from "eslint-config-next/typescript";
import prettier from "eslint-config-prettier/flat";
import boundaries from "eslint-plugin-boundaries";

/**
 * Luật phụ thuộc giữa các phần của frontend (architecture.md mục 6.3), kiểm bằng máy như ArchUnit ở backend:
 *   app -> features -> components, lib, types
 *   feature chỉ được import qua index.ts của nó
 *   kiểu sinh từ OpenAPI (types/) chỉ dùng trong features/x/api và lib
 */
const architecture = {
  files: ["src/**/*.{ts,tsx}"],
  ignores: ["src/**/*.test.{ts,tsx}", "src/test/**"],
  plugins: { boundaries },
  settings: {
    "import/resolver": { typescript: { alwaysTryTypes: true } },
    "boundaries/elements": [
      { type: "app", pattern: "src/app" },
      { type: "feature", pattern: "src/features/*", capture: ["feature"] },
      { type: "components", pattern: "src/components" },
      { type: "lib", pattern: "src/lib" },
      { type: "types", pattern: "src/types" },
    ],
  },
  rules: {
    "boundaries/dependencies": [
      "error",
      {
        default: "disallow",
        message:
          "{{from.element.types.[0]}} không được import {{to.element.types.[0]}} (architecture.md mục 6.3)",
        policies: [
          {
            from: { element: { type: "app" } },
            allow: { to: { element: { types: ["components", "lib"] } } },
          },
          {
            // Feature chỉ được import qua index.ts (import trong cùng một feature không bị kiểm)
            from: { element: { types: ["app", "feature"] } },
            allow: { to: { element: { type: "feature", fileInternalPath: "index.ts" } } },
            message: "Chỉ import feature qua index.ts của nó (@/features/<tên>), architecture.md mục 6.3",
          },
          {
            from: { element: { type: "feature" } },
            allow: { to: { element: { types: ["components", "lib"] } } },
          },
          {
            from: { element: { type: "feature", fileInternalPath: "api/**" } },
            allow: { to: { element: { type: "types" } } },
          },
          { from: { element: { type: "components" } }, allow: { to: { element: { type: "lib" } } } },
          { from: { element: { type: "lib" } }, allow: { to: { element: { type: "types" } } } },
        ],
      },
    ],
  },
};

const eslintConfig = defineConfig([
  ...nextVitals,
  ...nextTs,
  architecture,
  {
    rules: {
      "@typescript-eslint/no-explicit-any": "error",
    },
  },
  {
    // Nút, ô chọn và khung trang dùng component chung, để cả site cùng một kiểu (coding-conventions mục 11.3)
    files: ["src/**/*.tsx"],
    ignores: ["src/components/ui/**", "src/components/layout/**", "src/**/*.test.tsx"],
    rules: {
      "no-restricted-syntax": [
        "error",
        ...[
          ["button", "Button"],
          ["select", "Select"],
          ["main", "Page"],
        ].map(([element, component]) => ({
          selector: `JSXOpeningElement[name.name='${element}']`,
          message: `Dùng <${component}> trong components/ thay cho <${element}>.`,
        })),
      ],
    },
  },
  {
    // Mọi request đi qua client trong lib/ để có chung CSRF, cookie và ApiError (coding-conventions mục 13)
    files: ["src/**/*.{ts,tsx}"],
    ignores: ["src/lib/**", "src/**/*.test.{ts,tsx}", "src/test/**"],
    rules: {
      "no-restricted-globals": [
        "error",
        { name: "fetch", message: "Gọi API qua lib/api-client.ts hoặc lib/browser-api-client.ts." },
      ],
    },
  },
  prettier,
  globalIgnores([".next/**", "out/**", "build/**", "next-env.d.ts", "src/types/api.d.ts"]),
]);

export default eslintConfig;
