export const formatId = (id: string | number | undefined | null): string => {
  if (!id) return "-";
  const idStr = String(id);
  if (idStr.length <= 8) return idStr;
  return idStr.substring(0, 8) + "...";
};

export const copyToClipboard = (text: string): Promise<void> => {
  return navigator.clipboard.writeText(text);
};
