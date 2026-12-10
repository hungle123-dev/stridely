const APPAREL_SIZES = ["XXS", "XS", "S", "M", "L", "XL", "XXL", "XXXL"];
const NUMERIC = /^\d+(\.\d+)?$/;

/**
 * Thứ tự size như trên kệ: size số tăng dần (39, 40, 40.5), rồi size chữ theo thang (S < M < L < XL), còn lại theo chữ
 * cái. So chuỗi thông thường sẽ ra "L, M, S, XL" và "100" trước "39".
 */
export function compareSizes(a: string, b: string): number {
  const [groupA, keyA] = sortKey(a);
  const [groupB, keyB] = sortKey(b);
  if (groupA !== groupB) {
    return groupA - groupB;
  }
  if (typeof keyA === "number" && typeof keyB === "number") {
    return keyA - keyB;
  }
  return String(keyA).localeCompare(String(keyB));
}

function sortKey(size: string): [group: number, key: number | string] {
  if (NUMERIC.test(size)) {
    return [0, Number(size)];
  }
  const apparelRank = APPAREL_SIZES.indexOf(size.toUpperCase());
  if (apparelRank >= 0) {
    return [1, apparelRank];
  }
  return [2, size];
}
