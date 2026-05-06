export interface TanstackQueryHookBase {
  isPending: boolean
  error: Error | null
  refetch: () => void
}