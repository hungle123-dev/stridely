import { beforeEach, describe, expect, it, vi } from "vitest";

import { serverApiClient } from "@/lib/server-api-client";
import { ApiError } from "@/lib/api-error";

import { getProduct, toProductDetail } from "./get-product";

vi.mock("@/lib/server-api-client", () => ({ serverApiClient: { get: vi.fn() } }));

const response = {
  slug: "aero-run-3",
  name: "Aero Run 3",
  description: "Nhẹ, êm.",
  gender: "MEN",
  category: { slug: "running", name: "Giày chạy bộ" },
  priceFrom: { amount: "1890000", currency: "VND" },
  images: [{ url: "https://img.test/front.jpg", color: null }],
  variants: [
    {
      id: "0198f0a4-7b1c-7000-8000-000000000041",
      sku: "AR3-BLA-41",
      size: "41",
      color: "black",
      price: { amount: "1890000", currency: "VND" },
      inStock: true,
    },
  ],
};

function problem(status: number, type: string) {
  return new ApiError(status, { type: `https://stridely.dev/problems/${type}`, title: type, status });
}

describe("getProduct", () => {
  beforeEach(() => {
    vi.mocked(serverApiClient.get).mockReset();
  });

  it("maps the API response to the UI type", () => {
    expect(toProductDetail(response)).toEqual({
      slug: "aero-run-3",
      name: "Aero Run 3",
      description: "Nhẹ, êm.",
      categorySlug: "running",
      categoryName: "Giày chạy bộ",
      priceFrom: { amount: "1890000", currency: "VND" },
      images: [{ url: "https://img.test/front.jpg", color: null }],
      variants: [
        {
          id: "0198f0a4-7b1c-7000-8000-000000000041",
          sku: "AR3-BLA-41",
          size: "41",
          color: "black",
          price: { amount: "1890000", currency: "VND" },
          inStock: true,
        },
      ],
    });
  });

  it("gives null for a product that does not exist or is hidden", async () => {
    vi.mocked(serverApiClient.get).mockRejectedValue(problem(404, "not-found"));

    await expect(getProduct("hidden-prototype")).resolves.toBeNull();
  });

  it("lets other errors through so the error boundary shows them", async () => {
    vi.mocked(serverApiClient.get).mockRejectedValue(problem(500, "internal-error"));

    await expect(getProduct("aero-run-3-boom")).rejects.toThrow(ApiError);
  });

  it("escapes the slug in the URL", async () => {
    vi.mocked(serverApiClient.get).mockResolvedValue(response);

    await getProduct("a/b?c");

    expect(serverApiClient.get).toHaveBeenCalledWith("/api/v1/products/a%2Fb%3Fc");
  });
});
