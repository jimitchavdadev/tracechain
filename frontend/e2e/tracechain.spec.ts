import { test, expect } from '@playwright/test';

test('TraceChain loads genealogy graph, performs lot lookup, and registers new lot', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'TraceChain' })).toBeVisible();
  await expect(page.getByText('Batch Genealogy & Checkpoints')).toBeVisible();

  await page.getByRole('button', { name: 'QR / Lot Lookup' }).click();
  await expect(page.getByText('RAW-AL-100 (Aerospace Aluminum Billet)')).toBeVisible();

  await page.getByRole('button', { name: 'Register Lot' }).click();
  await expect(page.getByText(/Lot LOT-BATCH-\d+ registered in genealogy graph\./)).toBeVisible();
});
